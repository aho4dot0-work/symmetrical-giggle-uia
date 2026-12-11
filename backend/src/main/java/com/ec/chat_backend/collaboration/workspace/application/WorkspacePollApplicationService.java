package com.ec.chat_backend.collaboration.workspace.application;

import com.ec.chat_backend.api.error.BadRequestException;
import com.ec.chat_backend.api.error.ConflictException;
import com.ec.chat_backend.api.error.ForbiddenException;
import com.ec.chat_backend.api.error.NotFoundException;
import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreatePollRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.VoteRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import com.ec.chat_backend.collaboration.workspace.domain.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Manages workspace polls, options, votes, and poll lifecycle. */
@Service
public class WorkspacePollApplicationService {
    private final WorkspaceRepository repository;
    private final WorkspaceAuthorizationService authorization;

    public WorkspacePollApplicationService(WorkspaceRepository repository, WorkspaceAuthorizationService authorization) {
        this.repository = repository;
        this.authorization = authorization;
    }

    @Transactional
    public Map<String, Object> createPoll(String workspaceId, String actorId, CreatePollRequest request) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.CREATE_POLLS);
        if (request.options().size() < 2 || request.options().stream().map(String::trim).distinct().count() < 2) {
            throw new BadRequestException("INVALID_POLL_OPTIONS", "A poll requires at least two distinct options.");
        }
        if (request.closesAt() != null && !request.closesAt().isAfter(Instant.now())) {
            throw new BadRequestException("INVALID_POLL_CLOSING_TIME", "Poll closing time must be in the future.");
        }
        String pollId = newId();
        repository.insertPoll(pollId, workspaceId, request.question().trim(),
                request.multipleChoice(), request.anonymous(), request.closesAt(), actorId);
        int position = 0;
        for (String option : request.options()) {
            repository.insertPollOption(newId(), pollId, option.trim(), position++);
        }
        audit(workspaceId, actorId, "POLL_CREATED", pollId, request.question());
        return pollDetail(workspaceId, actorId, pollId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listPolls(String workspaceId, String actorId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.VIEW_WORKSPACE);
        List<Map<String, Object>> polls = repository.findPolls(workspaceId);
        for (Map<String, Object> poll : polls) {
            poll.put("options", options((String) poll.get("id"), Boolean.TRUE.equals(poll.get("anonymous")), actorId));
            poll.put("totalVotes", totalVotes((String) poll.get("id")));
            poll.put("closed", isPollClosed((String) poll.get("id")));
        }
        return polls;
    }

    @Transactional
    public Map<String, Object> vote(
            String workspaceId, String actorId, String pollId, VoteRequest request) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.VOTE_POLLS);
        Map<String, Object> poll = requirePoll(workspaceId, pollId);
        if (isPollClosed(pollId)) {
            throw new ConflictException("POLL_CLOSED", "This poll is closed.");
        }
        boolean multipleChoice = Boolean.TRUE.equals(poll.get("multipleChoice"));
        if (!multipleChoice && request.optionIds().size() != 1) {
            throw new BadRequestException("SINGLE_CHOICE_POLL", "Select exactly one option for this poll.");
        }
        Set<String> optionIds = new LinkedHashSet<>(request.optionIds());
        if (optionIds.isEmpty()) {
            throw new BadRequestException("POLL_OPTION_REQUIRED", "At least one poll option is required.");
        }
        for (String optionId : optionIds) {
            if (!repository.pollOptionExists(pollId, optionId)) {
                throw new NotFoundException("POLL_OPTION_NOT_FOUND", "Poll option was not found.");
            }
        }
        if (!multipleChoice) {
            repository.deleteVotesByVoter(pollId, actorId);
        }
        for (String optionId : optionIds) {
            repository.insertPollVote(newId(), pollId, optionId, actorId);
        }
        return pollDetail(workspaceId, actorId, pollId);
    }

    @Transactional
    public Map<String, Object> closePoll(String workspaceId, String actorId, String pollId) {
        authorization.requireMember(workspaceId, actorId);
        Map<String, Object> poll = requirePoll(workspaceId, pollId);
        if (!authorization.hasPermission(workspaceId, actorId, WorkspacePermission.MANAGE_POLLS)
                && !actorId.equals(poll.get("createdById"))) {
            throw new ForbiddenException("POLL_MANAGEMENT_DENIED",
                    "Only the poll creator or a poll manager can close this poll.");
        }
        repository.closePoll(workspaceId, pollId);
        audit(workspaceId, actorId, "POLL_CLOSED", pollId, "Poll closed");
        return pollDetail(workspaceId, actorId, pollId);
    }

    private Map<String, Object> pollDetail(String workspaceId, String actorId, String pollId) {
        authorization.requireMember(workspaceId, actorId);
        Map<String, Object> poll = requirePoll(workspaceId, pollId);
        poll.put("options", options(pollId, Boolean.TRUE.equals(poll.get("anonymous")), actorId));
        poll.put("totalVotes", totalVotes(pollId));
        poll.put("closed", isPollClosed(pollId));
        return poll;
    }

    private Map<String, Object> requirePoll(String workspaceId, String pollId) {
        return repository.findPoll(workspaceId, pollId)
                .orElseThrow(() -> new NotFoundException(
                        "WORKSPACE_POLL_NOT_FOUND", "Workspace poll was not found."));
    }

    private List<Map<String, Object>> options(String pollId, boolean anonymous, String actorId) {
        List<Map<String, Object>> result = repository.findPollOptions(pollId, actorId);
        for (Map<String, Object> option : result) {
            if (!anonymous) {
                option.put("voterIds", repository.findPollVoterIds((String) option.get("id")));
            }
        }
        return result;
    }


    private boolean isPollClosed(String pollId) {
        return repository.isPollClosed(pollId);
    }

    private int totalVotes(String pollId) {
        return repository.countDistinctPollVoters(pollId);
    }

    private void audit(String workspaceId, String actorId, String action, String targetId, String details) {
        repository.insertAuditEvent(workspaceId, actorId, action, targetId, details);
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
