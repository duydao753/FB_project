package com.bql.feedback.dto;

import com.bql.feedback.model.FeedbackType;
import jakarta.validation.constraints.Size;

public record CreateFeedbackRequestDto(
        Long customerId,
        FeedbackType type,
        @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự") String title,
        @Size(max = 4000, message = "Nội dung tối đa 4000 ký tự") String content,
        Long categoryId,
        @Size(max = 120, message = "Tên dịch vụ tối đa 120 ký tự") String serviceName,
        @Size(max = 255, message = "Vị trí tối đa 255 ký tự") String location,
        @Size(max = 50, message = "Mã căn hộ tối đa 50 ký tự") String apartmentCode,
        Long aboutStaffId
) {
}
