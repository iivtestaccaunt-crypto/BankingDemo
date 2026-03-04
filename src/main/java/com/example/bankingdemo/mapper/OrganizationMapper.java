package com.example.bankingdemo.mapper;

import com.example.bankingdemo.Entity.Organizations;
import com.example.bankingdemo.dto.OrganizationDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrganizationMapper {

    private final OrgCategoryMapper orgCategoryMapper;

    public OrganizationMapper(OrgCategoryMapper orgCategoryMapper) {
        this.orgCategoryMapper = orgCategoryMapper;
    }

    public OrganizationDto toDto(Organizations organization) {
        if (organization == null) {
            return null;
        }
        return OrganizationDto.builder()
                .id(organization.getId())
                .name(organization.getName())
                .parentId(organization.getParentId())
                .categories(
                        organization.getCategories() != null ?
                                orgCategoryMapper.toDtoSet(new ArrayList<>(organization.getCategories())) :
                                null
                )
                .createdAt(organization.getCreatedAt())
                .updatedAt(organization.getUpdatedAt())
                .build();
    }

    public List<OrganizationDto> toDtoList(List<Organizations> organizations) {
        return organizations.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Organizations toEntity(OrganizationDto organizationDto) {
        if (organizationDto == null) {
            return null;
        }
        Organizations organization = new Organizations();
        organization.setId(organizationDto.getId());
        organization.setName(organizationDto.getName());
        organization.setParentId(organizationDto.getParentId());
        return organization;
    }
}
