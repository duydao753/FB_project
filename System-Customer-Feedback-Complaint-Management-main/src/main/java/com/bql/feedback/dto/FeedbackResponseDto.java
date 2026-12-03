package com.bql.feedback.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record FeedbackResponseDto(
        Long id,
        String code,
        String title,
        String content,
        String type,
        String priority,
        String status,
        String apartmentCode,
        String location,
        String serviceName,
        Long customerId,
        Long categoryId,
        Long autoCategoryId,
        String classifiedBy,
        double autoConfidence,
        Long assignedStaffId,
        boolean afterHours,
        boolean missingInfo,
        boolean requiresManagerApproval,
        Long duplicateOfId,
        int duplicateCount,
        List<Long> suspectedDuplicateIds,
        LocalDateTime responseDueAt,
        LocalDateTime resolveDueAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        boolean escalated,
        int reopenCount,
        String resolutionSummary,
        List<Map<String, Object>> responses,
        List<Map<String, Object>> assignments,
        List<Map<String, Object>> history,
        Map<String, Object> rating,
        Map<String, Object> approval
) {
}
