package com.bql.feedback.passwordreset;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Bật @Async để gửi mail chạy nền (chỉ phục vụ module quên mật khẩu). */
@Configuration
@EnableAsync
public class PasswordResetAsyncConfig {
}
