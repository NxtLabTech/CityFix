package com.cityfix.dto;

import com.cityfix.model.Category;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateReportRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotNull Category category,
        @NotBlank @Size(max = 255) String area,
        @Size(max = 255) String address,
        @NotBlank @Size(max = 255) String reporterName,
        @NotBlank @Email @Size(max = 255) String reporterEmail) {

    public CreateReportRequest {
        title = title == null ? null : title.trim();
        description = description == null ? null : description.trim();
        area = area == null ? null : area.trim();
        address = (address == null || address.isBlank()) ? null : address.trim();
        reporterName = reporterName == null ? null : reporterName.trim();
        reporterEmail = reporterEmail == null ? null : reporterEmail.trim();
    }
}
