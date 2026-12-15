package com.explam.kiemtradauvao.controller;


import com.explam.kiemtradauvao.dto.CompanyRequest;
import com.explam.kiemtradauvao.dto.CompanyResponse;
import com.explam.kiemtradauvao.dto.PageResponse;
import com.explam.kiemtradauvao.service.CompanyService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
public class CompanyController {
    private final CompanyService companyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyResponse create(@Valid @RequestBody CompanyRequest request) { return companyService.create(request); }

    @GetMapping
    public PageResponse<CompanyResponse> getAll(@PageableDefault(size = 20) Pageable pageable) { return companyService.getAll(pageable); }

    @GetMapping("/{id}")
    public CompanyResponse getById(@PathVariable @Positive Long id) { return companyService.getById(id); }

    @PutMapping("/{id}")
    public CompanyResponse update(@PathVariable @Positive Long id, @Valid @RequestBody CompanyRequest request) { return companyService.update(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) { companyService.delete(id); }
}
