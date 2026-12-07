package com.ec.chat_backend.communication.presence.presentation;

/**
 * Request payload specifying the presence state to apply to the authenticated account.
 */
public class PresenceUpdateRequest {
    /** Requested status name: {@code ONLINE}, {@code OFFLINE}, or {@code AWAY}. */
    private String status;

    /** Creates an empty request for JSON deserialization. */
    public PresenceUpdateRequest() {}

    /**
     * Creates a request with the desired status name.
     * @param status requested presence state
     */
    public PresenceUpdateRequest(String status) {
        this.status = status;
    }

    /** @return requested presence state name */
    public String getStatus() { return status; }
    /** @param status requested presence state name */
    public void setStatus(String status) { this.status = status; }
}
