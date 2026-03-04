package com.example.bankingdemo.Service;
import com.example.bankingdemo.Entity.OrgCategory;
import com.example.bankingdemo.dto.OrgCategoryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrgCategoryService {

    OrgCategoryDto createCategory(OrgCategoryDto categoryDto);

    OrgCategoryDto getCategoryById(Long id);

    Page<OrgCategoryDto> getAllCategories(Pageable pageable);

    OrgCategoryDto updateCategory(Long id, OrgCategoryDto categoryDto);

    void deleteCategory(Long id);

    OrgCategory getCategoryEntityById(Long id); // For internal use
}
