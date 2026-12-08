package com.ec.chat_backend.communication.messaging.application.service;

import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import com.ec.chat_backend.communication.messaging.domain.model.MessageStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages recipient-specific message delivery and read acknowledgements.
 *
 * <p>Every state transition is scoped to a message that the recipient is authorized to access.
 * This application service is the single entry point for REST and future real-time delivery
 * acknowledgements.
 */
@Service
public class MessageDeliveryService {

    /** Repository used to load and persist recipient-specific delivery states. */
    private final MessageDeliveryStatusRepository deliveryStatusRepository;

    /** Authorization component used to validate message and conversation access. */
    private final MessageAuthorizationService authorizationService;

    /**
     * Creates the delivery service with its persistence and authorization dependencies.
     *
     * @param deliveryStatusRepository persistence port for recipient delivery states
     * @param authorizationService authorization component for message access
     */
    public MessageDeliveryService(
            MessageDeliveryStatusRepository deliveryStatusRepository,
            MessageAuthorizationService authorizationService) {
        this.deliveryStatusRepository = deliveryStatusRepository;
        this.authorizationService = authorizationService;
    }

    /**
     * Marks a message as delivered for an authorized recipient.
     *
     * @param conversationId conversation identifier from the request route
     * @param messageId message identifier
     * @param recipientId authenticated recipient account identifier
     */
    @Transactional
    public void markAsDelivered(String conversationId, String messageId, String recipientId) {
        authorizationService.requireMessageAccess(conversationId, messageId, recipientId);
        findDeliveryStatus(messageId, recipientId).ifPresent(status -> {
            status.markAsDelivered();
            deliveryStatusRepository.save(status);
        });
    }

    /**
     * Marks a message as read for an authorized recipient.
     *
     * @param conversationId conversation identifier from the request route
     * @param messageId message identifier
     * @param recipientId authenticated recipient account identifier
     */
    @Transactional
    public void markAsRead(String conversationId, String messageId, String recipientId) {
        authorizationService.requireMessageAccess(conversationId, messageId, recipientId);
        findDeliveryStatus(messageId, recipientId).ifPresent(status -> {
            status.markAsRead();
            deliveryStatusRepository.save(status);
        });
    }

    /**
     * Retrieves a recipient's delivery state, defaulting to {@link MessageStatus#SENT}.
     *
     * @param messageId message identifier
     * @param recipientId recipient account identifier
     * @return recipient-specific state or the initial sent state when no record exists
     */
    @Transactional(readOnly = true)
    public MessageStatus getMessageStatus(String messageId, String recipientId) {
        return findDeliveryStatus(messageId, recipientId)
                .map(MessageDeliveryStatus::getStatus)
                .orElse(MessageStatus.SENT);
    }

    /**
     * Finds the delivery-state record for a message and recipient pair.
     *
     * @param messageId message identifier
     * @param recipientId recipient account identifier
     * @return matching delivery-state record when present
     */
    private Optional<MessageDeliveryStatus> findDeliveryStatus(
            String messageId,
            String recipientId) {
        return deliveryStatusRepository.findByMessageIdAndUserId(messageId, recipientId);
    }
}
