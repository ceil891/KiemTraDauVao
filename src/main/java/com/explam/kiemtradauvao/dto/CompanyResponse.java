package com.explam.kiemtradauvao.dto;

import com.explam.kiemtradauvao.entity.Company;

public record CompanyResponse(
        Long id,
        String name,
        String address,
        String website
) {
    public static CompanyResponse from(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getAddress(),
                company.getWebsite()
        );
    }
}
