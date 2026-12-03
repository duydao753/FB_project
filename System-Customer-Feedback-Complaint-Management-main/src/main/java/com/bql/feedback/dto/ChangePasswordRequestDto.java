package com.bql.feedback.dto;

import jakarta.validation.constraints.Size;

public record ChangePasswordRequestDto(
        @Size(max = 128, message = "Mật khẩu tối đa 128 ký tự") String currentPassword,
        @Size(max = 128, message = "Mật khẩu tối đa 128 ký tự") String newPassword
) {
}
