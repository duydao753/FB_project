package com.bql.feedback.passwordreset;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    long countByUserAccountIdAndCreatedAtAfter(Long userAccountId, LocalDateTime after);

    /** Vô hiệu hóa mọi token còn hiệu lực của 1 tài khoản (khi tạo token mới hoặc khi đã đổi mật khẩu). */
    @Modifying
    @Query("update PasswordResetToken t set t.usedAt = :now where t.userAccountId = :accountId and t.usedAt is null")
    int invalidateAllForAccount(@Param("accountId") Long accountId, @Param("now") LocalDateTime now);
}
