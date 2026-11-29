package com.cityfix.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpvoteRequest(@NotBlank @Email @Size(max = 255) String voterEmail) {

    public UpvoteRequest {
        voterEmail = voterEmail == null ? null : voterEmail.trim();
    }
}
