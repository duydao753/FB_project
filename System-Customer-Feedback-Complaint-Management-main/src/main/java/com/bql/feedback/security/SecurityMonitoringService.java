package com.bql.feedback.security;

import com.bql.feedback.service.AuditService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// Chức năng giám sát bảo mật (ghi log và đếm số request bị chặn 401, 403, 429)
@Service
public class SecurityMonitoringService {

    private static final Logger log = LoggerFactory.getLogger(SecurityMonitoringService.class);

    private final MeterRegistry meterRegistry;
    private final AuditService auditService;

    public SecurityMonitoringService(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        this(meterRegistryProvider, null);
    }

    @Autowired
    public SecurityMonitoringService(
            ObjectProvider<MeterRegistry> meterRegistryProvider,
            ObjectProvider<AuditService> auditServiceProvider
    ) {
        this.meterRegistry = meterRegistryProvider != null ? meterRegistryProvider.getIfAvailable() : null;
        this.auditService = auditServiceProvider != null ? auditServiceProvider.getIfAvailable() : null;
    }

    public void recordBlockedRequest(int status, String method, String path, String reason) {
        log.warn("SECURITY_BLOCKED status={} method={} path={} reason={}",
                status, safe(method), safe(path), safe(reason));
        if (meterRegistry != null) {
            Counter.builder("security.http.blocked")
                    .description("Count of HTTP requests blocked by security controls (401/403/429)")
                    .tag("status", String.valueOf(status))
                    .register(meterRegistry)
                    .increment();
        }
        if (auditService != null) {
            if (status == 403) {
                auditService.record(
                        AuditService.resolveCurrentActor(),
                        "ACCESS_DENIED",
                        safe(method) + " " + safe(path),
                        AuditService.resolveClientIp(),
                        "DENIED",
                        reason
                );
            } else if (status == 429) {
                auditService.record(
                        AuditService.resolveCurrentActor(),
                        "RATE_LIMITED",
                        safe(method) + " " + safe(path),
                        AuditService.resolveClientIp(),
                        "BLOCKED",
                        reason
                );
            }
        }
    }

    private static String safe(String value) {
        return value == null ? "-" : value.replaceAll("[\\r\\n]", "_");
    }
}
