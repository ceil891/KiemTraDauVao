package com.explam.kiemtradauvao.controller;

import com.explam.kiemtradauvao.dto.ApplicationRequest;
import com.explam.kiemtradauvao.dto.ApplicationResponse;
import com.explam.kiemtradauvao.dto.JobRequest;
import com.explam.kiemtradauvao.dto.JobResponse;
import com.explam.kiemtradauvao.dto.PageResponse;
import com.explam.kiemtradauvao.entity.JobStatus;
import com.explam.kiemtradauvao.service.ApplicationService;
import com.explam.kiemtradauvao.service.JobService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {
    private final JobService jobService;
    private final ApplicationService applicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@Valid @RequestBody JobRequest request) { return jobService.create(request); }

    @GetMapping
    public PageResponse<JobResponse> search(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String location,
                                            @RequestParam(required = false) JobStatus status,
                                            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return jobService.search(keyword, location, status, pageable);
    }

    @GetMapping("/{id}")
    public JobResponse getById(@PathVariable @Positive Long id) { return jobService.getById(id); }

    @PutMapping("/{id}")
    public JobResponse update(@PathVariable @Positive Long id, @Valid @RequestBody JobRequest request) { return jobService.update(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) { jobService.delete(id); }

    @PostMapping("/{id}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(@PathVariable @Positive Long id, @Valid @RequestBody ApplicationRequest request) {
        return applicationService.apply(id, request);
    }
}
