package com.explam.kiemtradauvao.service;

import com.explam.kiemtradauvao.dto.CompanyRequest;
import com.explam.kiemtradauvao.dto.CompanyResponse;
import com.explam.kiemtradauvao.dto.PageResponse;
import com.explam.kiemtradauvao.entity.Company;
import com.explam.kiemtradauvao.exception.ConflictException;
import com.explam.kiemtradauvao.exception.ResourceNotFoundException;
import com.explam.kiemtradauvao.repository.CompanyRepository;
import com.explam.kiemtradauvao.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;

    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        Company company = Company.builder()
                .name(request.name().trim())
                .address(request.address().trim())
                .website(trimToNull(request.website()))
                .build();
        return CompanyResponse.from(companyRepository.save(company));
    }

    @Transactional(readOnly = true)
    public CompanyResponse getById(Long id) {
        return CompanyResponse.from(findCompanyOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<CompanyResponse> getAll(Pageable pageable) {
        return PageResponse.from(companyRepository.findAll(pageable).map(CompanyResponse::from));
    }

    @Transactional
    public CompanyResponse update(Long id, CompanyRequest request) {
        Company company = findCompanyOrThrow(id);
        company.setName(request.name().trim());
        company.setAddress(request.address().trim());
        company.setWebsite(trimToNull(request.website()));
        return CompanyResponse.from(companyRepository.save(company));
    }

    @Transactional
    public void delete(Long id) {
        Company company = findCompanyOrThrow(id);
        if (jobRepository.existsByCompanyId(id)) {
            throw new ConflictException("Cannot delete company with existing jobs");
        }
        companyRepository.delete(company);
    }

    private Company findCompanyOrThrow(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
