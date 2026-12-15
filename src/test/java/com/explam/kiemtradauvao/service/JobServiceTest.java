package com.explam.kiemtradauvao.service;

import com.explam.kiemtradauvao.dto.JobRequest;
import com.explam.kiemtradauvao.entity.Company;
import com.explam.kiemtradauvao.exception.BadRequestException;
import com.explam.kiemtradauvao.repository.ApplicationRepository;
import com.explam.kiemtradauvao.repository.CompanyRepository;
import com.explam.kiemtradauvao.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {
    @Mock JobRepository jobRepository;
    @Mock CompanyRepository companyRepository;
    @Mock ApplicationRepository applicationRepository;
    @InjectMocks JobService service;

    @Test void rejectsMinimumSalaryAboveMaximum() {
        JobRequest request = new JobRequest("Engineer", "Description", new BigDecimal("200"), new BigDecimal("100"), "Hanoi", com.explam.kiemtradauvao.entity.JobStatus.OPEN, 1L);
        assertThrows(BadRequestException.class, () -> service.create(request));
        verifyNoInteractions(jobRepository, companyRepository, applicationRepository);
    }
}
