package com.bql.feedback.controller;

import com.bql.feedback.dto.FeedbackResponseDto;
import com.bql.feedback.security.SecurityUtils;
import com.bql.feedback.service.FeedbackService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final FeedbackService feedbackService;

    public AssignmentController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // GET /api/assignments/mine (SC-15)
    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('DEPT_STAFF', 'CS_STAFF', 'CS_MANAGER')")
    public ResponseEntity<List<Map<String, Object>>> listMine() {
        return ResponseEntity.ok(feedbackService.listMyAssignments(SecurityUtils.currentUser()));
    }

    // PATCH /api/assignments/{id}/result (UC-10)
    @PatchMapping("/{id}/result")
    @PreAuthorize("hasAnyRole('DEPT_STAFF', 'CS_STAFF', 'CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> submitResult(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.ok(
                feedbackService.submitAssignmentResult(id, SecurityUtils.currentUser(), body));
    }
}
