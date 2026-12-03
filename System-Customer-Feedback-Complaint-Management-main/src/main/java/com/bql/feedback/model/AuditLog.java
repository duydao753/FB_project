package com.bql.feedback.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Nhật ký kiểm toán bảo mật và thao tác quản trị (audit_logs). */
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String actor;

    @Column(nullable = false, length = 80)
    private String action;

    @Column(nullable = false, length = 255)
    private String target;

    @Column(nullable = false, length = 64)
    private String ip;

    @Column(nullable = false, length = 40)
    private String outcome;

    @Column(length = 500)
    private String detail;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected AuditLog() {
    }

    public AuditLog(String actor, String action, String target, String ip, String outcome, String detail, LocalDateTime createdAt) {
        this.actor = actor;
        this.action = action;
        this.target = target;
        this.ip = ip;
        this.outcome = outcome;
        this.detail = detail;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getActor() { return actor; }
    public String getAction() { return action; }
    public String getTarget() { return target; }
    public String getIp() { return ip; }
    public String getOutcome() { return outcome; }
    public String getDetail() { return detail; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
