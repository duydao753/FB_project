package com.bql.feedback.controller;

import com.bql.feedback.dto.CreateFeedbackRequestDto;
import com.bql.feedback.dto.FeedbackResponseDto;
import com.bql.feedback.dto.MergeFeedbackRequestDto;
import com.bql.feedback.security.SecurityUtils;
import com.bql.feedback.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Chức năng quản lý phiếu phản hồi và khiếu nại của cư dân
@RestController
@RequestMapping("/api/feedbacks")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // Tạo mới phiếu phản hồi / khiếu nại (cư dân gửi)
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<FeedbackResponseDto> create(@Valid @RequestBody CreateFeedbackRequestDto request) {
        FeedbackService.CreateFeedbackResult result =
                feedbackService.createFeedback(SecurityUtils.currentCustomerId(), request);
        HttpStatus status = result.idempotentHit() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(result.feedback());
    }

    // Lấy toàn bộ danh sách phiếu phản hồi (dành cho nhân viên & quản lý)
    @GetMapping
    @PreAuthorize("hasAnyRole('CS_STAFF', 'DEPT_STAFF', 'CS_MANAGER')")
    public ResponseEntity<List<FeedbackResponseDto>> getAll() {
        return ResponseEntity.ok(feedbackService.getAllFeedbacks());
    }

    // Lấy danh sách phiếu phản hồi của cư dân đang đăng nhập
    @GetMapping("/mine")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Page<FeedbackResponseDto>> getMine(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(feedbackService.getMyFeedbacks(SecurityUtils.currentCustomerId(), pageable));
    }

    // Xem chi tiết một phiếu phản hồi của chính cư dân
    @GetMapping("/mine/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<FeedbackResponseDto> getMineById(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.getMyFeedbackById(id, SecurityUtils.currentCustomerId()));
    }

    // Tra cứu phiếu phản hồi theo mã phiếu
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'CS_STAFF', 'DEPT_STAFF', 'CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(feedbackService.getFeedbackByCode(code, SecurityUtils.currentUser()));
    }

    // Xem chi tiết phiếu phản hồi theo ID (nhân viên & quản lý)
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CS_STAFF', 'DEPT_STAFF', 'CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.getFeedbackById(id));
    }

    // Gộp phiếu phản hồi bị trùng vào phiếu gốc
    @PostMapping("/{id}/merge")
    @PreAuthorize("hasAnyRole('CS_STAFF', 'CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> mergeDuplicate(
            @PathVariable Long id,
            @RequestBody MergeFeedbackRequestDto request
    ) {
        return ResponseEntity.ok(
                feedbackService.mergeDuplicateFeedback(id, SecurityUtils.currentStaffId(), request));
    }

    // Phân loại loại phiếu và mức độ ưu tiên
    @PatchMapping("/{id}/classification")
    @PreAuthorize("hasAnyRole('CS_STAFF', 'CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> classify(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.ok(
                feedbackService.classifyFeedback(id, SecurityUtils.currentStaffId(), body));
    }

    // Giao phiếu phản hồi cho bộ phận xử lý
    @PostMapping("/{id}/assignments")
    @PreAuthorize("hasAnyRole('CS_STAFF', 'CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> assign(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.assignFeedback(id, SecurityUtils.currentStaffId(), body));
    }

    // Gửi phản hồi hoặc ghi chú nội bộ trên phiếu
    @PostMapping("/{id}/responses")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'CS_STAFF', 'DEPT_STAFF', 'CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> respond(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.addResponse(id, SecurityUtils.currentUser(), body));
    }

    // Cập nhật trạng thái xử lý phiếu
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('CS_STAFF', 'DEPT_STAFF', 'CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> changeStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.ok(
                feedbackService.changeStatus(id, SecurityUtils.currentUser(), body));
    }

    // Chuyển cấp phiếu lên Quản lý xử lý
    @PostMapping("/{id}/escalation")
    @PreAuthorize("hasAnyRole('CS_STAFF', 'CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> escalate(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.escalateFeedback(id, SecurityUtils.currentStaffId(), body));
    }

    // Quản lý duyệt hoặc từ chối phương án xử lý phiếu khẩn cấp
    @PostMapping("/{id}/approval")
    @PreAuthorize("hasRole('CS_MANAGER')")
    public ResponseEntity<FeedbackResponseDto> approve(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.ok(
                feedbackService.approveFeedback(id, SecurityUtils.currentStaffId(), body));
    }

    // Cư dân đánh giá mức độ hài lòng sau khi phiếu đã giải quyết
    @PostMapping("/{id}/rating")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<FeedbackResponseDto> rate(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.rateFeedback(id, SecurityUtils.currentCustomerId(), body));
    }

    // Cư dân yêu cầu mở lại phiếu nếu chưa hài lòng với kết quả
    @PostMapping("/{id}/reopen")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<FeedbackResponseDto> reopen(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.ok(
                feedbackService.reopenFeedback(id, SecurityUtils.currentCustomerId(), body));
    }
}
