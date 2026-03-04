package com.example.bankingdemo.Service;

import com.example.bankingdemo.Entity.Organizations;
import com.example.bankingdemo.dto.OrganizationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrganizationService {

    OrganizationDto createOrganization(OrganizationDto organizationDto);

    OrganizationDto getOrganizationById(Long id);

    Page<OrganizationDto> getAllOrganizations(Pageable pageable);

    Page<OrganizationDto> getOrganizationsByParentId(Long parentId, Pageable pageable);

    OrganizationDto updateOrganization(Long id, OrganizationDto organizationDto);

    void deleteOrganization(Long id);

    Organizations getOrganizationEntityById(Long id); // For internal use
}