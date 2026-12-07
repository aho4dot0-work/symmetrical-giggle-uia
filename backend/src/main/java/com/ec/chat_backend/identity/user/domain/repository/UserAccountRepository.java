package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.AuthenticationProvider;
import com.ec.chat_backend.identity.user.domain.model.ProviderType;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import java.util.Optional;

/**
 * Persistence port for user accounts and their linked authentication identities.
 */
public interface UserAccountRepository {
    /**
     * Looks up an account by its canonical primary email.
     * @param primaryEmail canonical email address
     * @return matching account when present
     */
    Optional<UserAccount> findByPrimaryEmail(String primaryEmail);
    /**
     * Looks up an account by its VDSpace-managed email address.
     * @param vdspaceEmail VDSpace email address
     * @return matching account when present
     */
    Optional<UserAccount> findByVdspaceEmail(String vdspaceEmail);
    /**
     * Looks up an account by the email associated with its Google identity.
     * @param googleEmail Google account email address
     * @return matching account when present
     */
    Optional<UserAccount> findByGoogleEmail(String googleEmail);
    /**
     * Looks up an account by username.
     * @param username public account username
     * @return matching account when present
     */
    Optional<UserAccount> findByUsername(String username);
    /**
     * Looks up an account by linked provider type and provider-specific key.
     * @param providerType authentication provider category
     * @param providerKey provider-specific identity key
     * @return matching account when present
     */
    Optional<UserAccount> findByProvider(ProviderType providerType, String providerKey);
    /**
     * Looks up an account by its unique identifier.
     * @param id account identifier
     * @return matching account when present
     */
    Optional<UserAccount> findById(String id);
    /**
     * Persists an account and its linked authentication-provider state.
     * @param userAccount account aggregate to save
     * @return persisted account aggregate
     */
    UserAccount save(UserAccount userAccount);
    /**
     * Deletes the account identified by the supplied id.
     * @param id account identifier
     */
    void deleteById(String id);
    /**
     * Retrieves accounts in the supplied lifecycle state whose scheduled deletion is before a timestamp.
     * @param status account lifecycle state
     * @param dateTime exclusive deletion-time upper bound
     * @return matching accounts
     */
    java.util.List<UserAccount> findByStatusAndScheduledDeletionAtBefore(com.ec.chat_backend.identity.user.domain.model.UserStatus status, java.time.Instant dateTime);
    /**
     * Searches accounts by display name or username using a paginated query.
     * @param query search text
     * @param page zero-based page index
     * @param size maximum number of results
     * @return page of matching accounts and total-result metadata
     */
    com.ec.chat_backend.identity.user.domain.model.UserSearchPage searchByDisplayNameOrUsername(String query, int page, int size);

    /**
     * Finds a user account by primary email or any linked provider key that matches the email.
     * This is the canonical way to resolve an account from an email address across all providers.
     */
    default Optional<UserAccount> findByAnyEmail(String email) {
        if (email == null) return Optional.empty();
        String normalizedEmail = email.toLowerCase();
        return findByPrimaryEmail(normalizedEmail)
                .or(() -> findByVdspaceEmail(normalizedEmail))
                .or(() -> findByGoogleEmail(normalizedEmail));
    }
}
