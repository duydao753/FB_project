package com.bql.feedback.controller;

import com.bql.feedback.model.AuditLog;
import com.bql.feedback.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API tra cứu nhật ký kiểm toán dành cho Quản lý CSKH (CS_MANAGER). */
@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasRole('CS_MANAGER')")
public class AuditLogController {

    private final AuditService auditService;

    public AuditLogController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLog>> listAuditLogs(@RequestParam(required = false) String action) {
        return ResponseEntity.ok(auditService.findRecent(action));
    }
}
