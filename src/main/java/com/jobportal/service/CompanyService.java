package com.jobportal.service;

import com.jobportal.dto.CompanyRequest;
import com.jobportal.dto.CompanyResponse;
import com.jobportal.entity.Company;
import com.jobportal.exception.BadRequestException;
import com.jobportal.repository.CompanyRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyResponse createCompany(CompanyRequest request) {
        companyRepository.findByName(request.getName()).ifPresent(company -> {
            throw new BadRequestException("Company with this name already exists");
        });

        Company savedCompany = companyRepository.save(
                Company.builder()
                        .name(request.getName())
                        .description(request.getDescription())
                        .build()
        );
        return toResponse(savedCompany);
    }

    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private CompanyResponse toResponse(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .description(company.getDescription())
                .build();
    }
}
