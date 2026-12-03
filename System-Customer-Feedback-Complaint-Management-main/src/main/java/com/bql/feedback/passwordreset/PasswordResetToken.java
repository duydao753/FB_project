package com.bql.feedback.passwordreset;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Token đặt lại mật khẩu (bảng riêng, không đụng tới bảng user_accounts).
 * Chỉ lưu HASH SHA-256 của token — token gốc chỉ nằm trong email gửi cho khách.
 */
@Entity
@Table(name = "password_reset_tokens", indexes = {
        @Index(name = "idx_prt_token_hash", columnList = "tokenHash", unique = true),
        @Index(name = "idx_prt_account", columnList = "userAccountId")
})
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String tokenHash;

    @Column(nullable = false)
    private Long userAccountId;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    private LocalDateTime usedAt;

    protected PasswordResetToken() {
    }

    public PasswordResetToken(String tokenHash, Long userAccountId, LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.tokenHash = tokenHash;
        this.userAccountId = userAccountId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public boolean isUsable(LocalDateTime now) {
        return usedAt == null && now.isBefore(expiresAt);
    }

    public Long getId() { return id; }
    public String getTokenHash() { return tokenHash; }
    public Long getUserAccountId() { return userAccountId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public LocalDateTime getUsedAt() { return usedAt; }
    public void setUsedAt(LocalDateTime usedAt) { this.usedAt = usedAt; }
}
