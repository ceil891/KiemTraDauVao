package com.explam.kiemtradauvao.service;

import com.explam.kiemtradauvao.dto.ApplicationRequest;
import com.explam.kiemtradauvao.dto.ApplicationResponse;
import com.explam.kiemtradauvao.entity.Application;
import com.explam.kiemtradauvao.entity.Job;
import com.explam.kiemtradauvao.entity.JobStatus;
import com.explam.kiemtradauvao.exception.ConflictException;
import com.explam.kiemtradauvao.exception.ResourceNotFoundException;
import com.explam.kiemtradauvao.repository.ApplicationRepository;
import com.explam.kiemtradauvao.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    @Transactional
    public ApplicationResponse apply(Long jobId, ApplicationRequest request) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        if (job.getStatus() == JobStatus.CLOSED) {
            throw new ConflictException("Cannot apply to a CLOSED job");
        }

        String normalizedEmail = request.email().trim().toLowerCase();
        if (applicationRepository.existsByJobIdAndEmailIgnoreCase(jobId, normalizedEmail)) {
            throw new ConflictException("Email already applied to this job");
        }

        Application application = Application.builder()
                .job(job)
                .fullName(request.fullName().trim())
                .email(normalizedEmail)
                .cvUrl(request.cvUrl().trim())
                .appliedAt(Instant.now())
                .build();

        return ApplicationResponse.from(applicationRepository.save(application));
    }
}
