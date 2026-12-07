package com.app.chatapp.authentication.domain.model;

public class RegisterResult {
    private final String userAccountId;
    private final String primaryEmail;

    public RegisterResult(String userAccountId, String primaryEmail) {
        this.userAccountId = userAccountId;
        this.primaryEmail = primaryEmail;
    }

    public String getUserAccountId() {
        return userAccountId;
    }

    public String getPrimaryEmail() {
        return primaryEmail;
    }
}
