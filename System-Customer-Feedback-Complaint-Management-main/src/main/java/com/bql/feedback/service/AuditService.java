package com.bql.feedback.service;

import com.bql.feedback.model.AuditLog;
import com.bql.feedback.repository.AuditLogRepository;
import com.bql.feedback.security.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;

/** Dịch vụ ghi nhận nhật ký kiểm toán bảo mật và thao tác nghiệp vụ vào bảng audit_logs. */
@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String actor, String action, String target, String ip, String outcome, String detail) {
        try {
            auditLogRepository.save(new AuditLog(
                    truncate(nonBlankOrDefault(actor, "anonymous"), 150),
                    truncate(nonBlankOrDefault(action, "UNKNOWN"), 80),
                    truncate(nonBlankOrDefault(target, "-"), 255),
                    truncate(nonBlankOrDefault(ip, resolveClientIp()), 64),
                    truncate(nonBlankOrDefault(outcome, "UNKNOWN"), 40),
                    detail != null ? truncate(detail, 500) : null,
                    LocalDateTime.now()
            ));
        } catch (Exception ex) {
            log.warn("Không thể ghi audit_logs action={} target={}: {}", action, target, ex.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordCurrentActor(String action, String target, String outcome, String detail) {
        record(resolveCurrentActor(), action, target, resolveClientIp(), outcome, detail);
    }

    public List<AuditLog> findRecent(String action) {
        if (action != null && !action.isBlank()) {
            return auditLogRepository.findTop100ByActionOrderByCreatedAtDescIdDesc(action.trim());
        }
        return auditLogRepository.findTop100ByOrderByCreatedAtDescIdDesc();
    }

    public static String resolveCurrentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthenticatedUser user) {
            return user.username() + " (" + user.role() + ")";
        }
        return "anonymous";
    }

    public static String resolveClientIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest req = attrs.getRequest();
            String xff = req.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) {
                return xff.split(",")[0].trim();
            }
            return req.getRemoteAddr();
        }
        return "-";
    }

    private static String nonBlankOrDefault(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    private static String truncate(String value, int maxLen) {
        return value.length() <= maxLen ? value : value.substring(0, maxLen);
    }
}
