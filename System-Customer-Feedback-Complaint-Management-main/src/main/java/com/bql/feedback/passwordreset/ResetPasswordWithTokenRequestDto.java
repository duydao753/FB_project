package com.bql.feedback.passwordreset;

public record ResetPasswordWithTokenRequestDto(String token, String newPassword) {
}
