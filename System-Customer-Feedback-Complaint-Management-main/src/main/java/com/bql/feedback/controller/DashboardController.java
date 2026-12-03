package com.bql.feedback.controller;

import com.bql.feedback.model.Feedback;
import com.bql.feedback.model.FeedbackStatus;
import com.bql.feedback.model.SatisfactionRating;
import com.bql.feedback.repository.FeedbackRepository;
import com.bql.feedback.repository.SatisfactionRatingRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasRole('CS_MANAGER')")
public class DashboardController {

    private final FeedbackRepository feedbackRepository;
    private final SatisfactionRatingRepository satisfactionRatingRepository;

    public DashboardController(
            FeedbackRepository feedbackRepository,
            SatisfactionRatingRepository satisfactionRatingRepository
    ) {
        this.feedbackRepository = feedbackRepository;
        this.satisfactionRatingRepository = satisfactionRatingRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboard() {
        List<Feedback> feedbacks = feedbackRepository.findByDeletedAtIsNull();
        List<SatisfactionRating> ratings = satisfactionRatingRepository.findAll();

        long total = feedbacks.size();
        long pendingApproval = feedbacks.stream()
                .filter(f -> f.getStatus() == FeedbackStatus.PENDING_APPROVAL)
                .count();
        long escalated = feedbacks.stream()
                .filter(Feedback::isEscalated)
                .count();
        long resolvedOrClosed = feedbacks.stream()
                .filter(f -> f.getStatus() == FeedbackStatus.RESOLVED || f.getStatus() == FeedbackStatus.CLOSED)
                .count();
        long resolvedRate = total == 0 ? 0 : Math.round((resolvedOrClosed * 100.0) / total);

        Double avgRating = ratings.isEmpty()
                ? null
                : Math.round(ratings.stream().mapToInt(SatisfactionRating::getStars).average().orElse(0.0) * 10.0) / 10.0;

        Map<String, Long> byStatus = new LinkedHashMap<>();
        Map<String, Long> byPriority = new LinkedHashMap<>();
        Map<String, Long> byType = new LinkedHashMap<>();

        for (Feedback f : feedbacks) {
            if (f.getStatus() != null) {
                byStatus.merge(f.getStatus().name(), 1L, Long::sum);
            }
            if (f.getPriority() != null) {
                byPriority.merge(f.getPriority().name(), 1L, Long::sum);
            }
            if (f.getType() != null) {
                byType.merge(f.getType().name(), 1L, Long::sum);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("pending_approval", pendingApproval);
        result.put("escalated", escalated);
        result.put("resolved_rate", resolvedRate);
        result.put("avg_rating", avgRating);
        result.put("rating_count", ratings.size());
        result.put("by_status", byStatus);
        result.put("by_priority", byPriority);
        result.put("by_type", byType);
        return ResponseEntity.ok(result);
    }
}
