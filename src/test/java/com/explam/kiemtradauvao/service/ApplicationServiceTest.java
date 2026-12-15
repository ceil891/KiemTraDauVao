package com.explam.kiemtradauvao.service;

import com.explam.kiemtradauvao.dto.ApplicationRequest;
import com.explam.kiemtradauvao.entity.*;
import com.explam.kiemtradauvao.exception.ConflictException;
import com.explam.kiemtradauvao.exception.ResourceNotFoundException;
import com.explam.kiemtradauvao.repository.ApplicationRepository;
import com.explam.kiemtradauvao.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {
    @Mock ApplicationRepository applicationRepository;
    @Mock JobRepository jobRepository;
    @InjectMocks ApplicationService service;

    private Job openJob() { return Job.builder().id(7L).title("Engineer").status(JobStatus.OPEN).company(Company.builder().id(2L).name("Acme").build()).build(); }
    private ApplicationRequest request() { return new ApplicationRequest("  Jane Doe ", " JANE@EXAMPLE.COM ", " https://example.com/cv "); }

    @Test void acceptsApplicationAndNormalizesFields() {
        Job job = openJob(); when(jobRepository.findById(7L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByJobIdAndEmailIgnoreCase(7L, "jane@example.com")).thenReturn(false);
        when(applicationRepository.save(any())).thenAnswer(inv -> { Application a = inv.getArgument(0); a.setId(1L); return a; });
        var response = service.apply(7L, request());
        assertEquals("jane@example.com", response.email()); assertEquals("Jane Doe", response.fullName());
        assertEquals("https://example.com/cv", response.cvUrl()); assertNotNull(response.appliedAt());
    }

    @Test void rejectsUnknownJob() {
        when(jobRepository.findById(7L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.apply(7L, request()));
        verifyNoInteractions(applicationRepository);
    }

    @Test void rejectsClosedJob() {
        Job job = openJob(); job.setStatus(JobStatus.CLOSED); when(jobRepository.findById(7L)).thenReturn(Optional.of(job));
        assertThrows(ConflictException.class, () -> service.apply(7L, request()));
        verify(applicationRepository, never()).save(any());
    }

    @Test void rejectsDuplicateEmailWithinJob() {
        when(jobRepository.findById(7L)).thenReturn(Optional.of(openJob()));
        when(applicationRepository.existsByJobIdAndEmailIgnoreCase(7L, "jane@example.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.apply(7L, request()));
        verify(applicationRepository, never()).save(any());
    }
}
