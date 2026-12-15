package com.explam.kiemtradauvao.service;

import com.explam.kiemtradauvao.dto.JobRequest;
import com.explam.kiemtradauvao.dto.JobResponse;
import com.explam.kiemtradauvao.dto.PageResponse;
import com.explam.kiemtradauvao.entity.Company;
import com.explam.kiemtradauvao.entity.Job;
import com.explam.kiemtradauvao.entity.JobStatus;
import com.explam.kiemtradauvao.exception.BadRequestException;
import com.explam.kiemtradauvao.exception.ConflictException;
import com.explam.kiemtradauvao.exception.ResourceNotFoundException;
import com.explam.kiemtradauvao.repository.ApplicationRepository;
import com.explam.kiemtradauvao.repository.CompanyRepository;
import com.explam.kiemtradauvao.repository.JobRepository;
import com.explam.kiemtradauvao.repository.JobSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;

    @Transactional
    public JobResponse create(JobRequest request) {
        validateSalaryRange(request.salaryMin(), request.salaryMax());
        Company company = findCompanyOrThrow(request.companyId());

        Job job = Job.builder()
                .title(request.title().trim())
                .description(request.description().trim())
                .salaryMin(request.salaryMin())
                .salaryMax(request.salaryMax())
                .location(request.location().trim())
                .status(request.status())
                .company(company)
                .build();

        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public JobResponse getById(Long id) {
        return JobResponse.from(findJobOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<JobResponse> search(String keyword, String location, JobStatus status, Pageable pageable) {
        Specification<Job> spec = JobSpecification.filterBy(keyword, location, status);
        return PageResponse.from(jobRepository.findAll(spec, pageable).map(JobResponse::from));
    }

    @Transactional
    public JobResponse update(Long id, JobRequest request) {
        validateSalaryRange(request.salaryMin(), request.salaryMax());
        Job job = findJobOrThrow(id);
        Company company = findCompanyOrThrow(request.companyId());

        job.setTitle(request.title().trim());
        job.setDescription(request.description().trim());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setLocation(request.location().trim());
        job.setStatus(request.status());
        job.setCompany(company);

        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public void delete(Long id) {
        Job job = findJobOrThrow(id);
        if (applicationRepository.existsByJobId(id)) {
            throw new ConflictException("Cannot delete job with existing applications");
        }
        jobRepository.delete(job);
    }

    private void validateSalaryRange(BigDecimal salaryMin, BigDecimal salaryMax) {
        if (salaryMin != null && salaryMax != null && salaryMin.compareTo(salaryMax) > 0) {
            throw new BadRequestException("salaryMin must be less than or equal to salaryMax");
        }
    }

    private Job findJobOrThrow(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    private Company findCompanyOrThrow(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
    }
}
