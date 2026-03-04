package com.example.bankingdemo.mapper;

import com.example.bankingdemo.Entity.OrgCategory;
import com.example.bankingdemo.dto.OrgCategoryDto;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class OrgCategoryMapper {

    public OrgCategoryDto toDto(OrgCategory category) {
        if (category == null) {
            return null;
        }
        return OrgCategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    public Set<OrgCategoryDto> toDtoSet(Collection<OrgCategory> categories) {
        return categories.stream()
                .map(this::toDto)
                .collect(Collectors.toSet());
    }


    public OrgCategory toEntity(OrgCategoryDto orgCategoryDto) {
        if (orgCategoryDto == null) {
            return null;
        }
        OrgCategory category = new OrgCategory();
        category.setId(orgCategoryDto.getId());
        category.setName(orgCategoryDto.getName());
        return category;
    }
}

