package com.explam.kiemtradauvao.dto;

import com.explam.kiemtradauvao.entity.JobStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record JobRequest(
        @NotBlank(message = "Job title is required")
        @Size(max = 200, message = "Job title must not exceed 200 characters")
        String title,

        @NotBlank(message = "Job description is required")
        String description,

        @DecimalMin(value = "0.0", inclusive = true, message = "salaryMin must be >= 0")
        BigDecimal salaryMin,

        @DecimalMin(value = "0.0", inclusive = true, message = "salaryMax must be >= 0")
        BigDecimal salaryMax,

        @NotBlank(message = "Location is required")
        @Size(max = 150, message = "Location must not exceed 150 characters")
        String location,

        @NotNull(message = "Job status is required")
        JobStatus status,

        @NotNull(message = "companyId is required")
        @Positive(message = "companyId must be positive")
        Long companyId
) {
}
