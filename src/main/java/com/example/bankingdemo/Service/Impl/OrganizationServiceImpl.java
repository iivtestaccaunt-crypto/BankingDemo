package com.example.bankingdemo.Service.Impl;
import com.example.bankingdemo.Entity.OrgCategory;
import com.example.bankingdemo.Entity.Organizations;
import com.example.bankingdemo.Service.OrgCategoryService;
import com.example.bankingdemo.Service.OrganizationService;
import com.example.bankingdemo.dto.OrganizationDto;
import com.example.bankingdemo.mapper.OrganizationMapper;
import com.example.bankingdemo.repository.OrganizationRepository;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
public class OrganizationServiceImpl implements OrganizationService {

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private OrganizationMapper organizationMapper;

    @Autowired
    private OrgCategoryService orgCategoryService;

    @Transactional
    @Override
    public OrganizationDto createOrganization(OrganizationDto organizationDto) {
        Organizations organization = organizationMapper.toEntity(organizationDto);

        if (organizationDto.getParentId() != null) {
            Organizations parent = getOrganizationEntityById(organizationDto.getParentId());
            organization.setParentId(parent.getId());
        }

        organization.setCategories(new HashSet<>());
        for (var catDto : organizationDto.getCategories()) {
            OrgCategory cat = orgCategoryService.getCategoryEntityById(catDto.getId());
            organization.getCategories().add(cat);
        }

        organization = organizationRepository.save(organization);
        return organizationMapper.toDto(organization);
    }

    @Transactional(readOnly = true)
    @Override
    public OrganizationDto getOrganizationById(Long id) {
        Organizations organization = getOrganizationEntityById(id);
        return organizationMapper.toDto(organization);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<OrganizationDto> getAllOrganizations(Pageable pageable) {
        return organizationRepository.findAll(pageable)
                .map(organizationMapper::toDto);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<OrganizationDto> getOrganizationsByParentId(Long parentId, Pageable pageable) {
        return organizationRepository.findByParentId(parentId, pageable)
                .map(organizationMapper::toDto);
    }

    @Transactional
    @Override
    public OrganizationDto updateOrganization(Long id, OrganizationDto organizationDto) {
        Organizations organization = getOrganizationEntityById(id);

        organization.setName(organizationDto.getName());
        organization.setParentId(organizationDto.getParentId());

        // Update categories
        Set<OrgCategory> categories = new HashSet<>();
        for (var catDto : organizationDto.getCategories()) {
            OrgCategory cat = orgCategoryService.getCategoryEntityById(catDto.getId());
            categories.add(cat);
        }
        organization.setCategories(categories);

        organization = organizationRepository.save(organization);
        return organizationMapper.toDto(organization);
    }

    @Transactional
    @Override
    public void deleteOrganization(Long id) {
        if (!organizationRepository.existsActiveById(id)) {
            throw new ResourceNotFoundException("Organization not found with id: " + id);
        }
        organizationRepository.softDeleteById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Organizations getOrganizationEntityById(Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
    }
}
