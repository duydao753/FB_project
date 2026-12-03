package com.bql.feedback.security;

public record AuthenticatedUser(
        Long accountId,
        String username,
        String role,
        Long customerId,
        Long staffId,
        boolean mustChangePassword
) {
    public AuthenticatedUser(Long accountId, String username, String role, Long customerId, Long staffId) {
        this(accountId, username, role, customerId, staffId, false);
    }
}
