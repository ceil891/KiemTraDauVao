package com.explam.kiemtradauvao.dto;

import com.explam.kiemtradauvao.entity.Job;
import com.explam.kiemtradauvao.entity.JobStatus;

import java.math.BigDecimal;

public record JobResponse(
        Long id,
        String title,
        String description,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String location,
        JobStatus status,
        Long companyId,
        String companyName
) {
    public static JobResponse from(Job job) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getLocation(),
                job.getStatus(),
                job.getCompany().getId(),
                job.getCompany().getName()
        );
    }
}
