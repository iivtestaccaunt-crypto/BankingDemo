package com.example.bankingdemo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationDto {
    private Long id;
    private String name;
    private Long parentId;
    private Set<OrgCategoryDto> categories;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
