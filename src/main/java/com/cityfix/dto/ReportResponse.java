package com.cityfix.dto;

import com.cityfix.model.Category;
import com.cityfix.model.Report;
import com.cityfix.model.ReportStatus;

import java.time.LocalDateTime;

public record ReportResponse(
        Long id,
        String title,
        String description,
        Category category,
        String area,
        String address,
        ReportStatus status,
        String reporterName,
        int upvoteCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime fixedAt) {

    public static ReportResponse from(Report report) {
        return new ReportResponse(
                report.getId(),
                report.getTitle(),
                report.getDescription(),
                report.getCategory(),
                report.getArea(),
                report.getAddress(),
                report.getStatus(),
                report.getReporterName(),
                report.getUpvoteCount(),
                report.getCreatedAt(),
                report.getUpdatedAt(),
                report.getFixedAt());
    }
}
