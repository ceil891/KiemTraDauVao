package com.explam.kiemtradauvao.dto;

import com.explam.kiemtradauvao.entity.Application;

import java.time.Instant;

public record ApplicationResponse(
        Long id,
        Long jobId,
        String jobTitle,
        String fullName,
        String email,
        String cvUrl,
        Instant appliedAt
) {
    public static ApplicationResponse from(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getFullName(),
                application.getEmail(),
                application.getCvUrl(),
                application.getAppliedAt()
        );
    }
}
