package com.example.bankingdemo.Service.Impl;
import com.example.bankingdemo.Entity.OrgCategory;
import com.example.bankingdemo.Service.OrgCategoryService;
import com.example.bankingdemo.dto.OrgCategoryDto;
import com.example.bankingdemo.mapper.OrgCategoryMapper;
import com.example.bankingdemo.repository.OrgCategoryRepository;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrgCategoryServiceImpl implements OrgCategoryService {

    @Autowired
    private OrgCategoryRepository categoryRepository;

    @Autowired
    private OrgCategoryMapper categoryMapper;

    @Transactional
    @Override
    public OrgCategoryDto createCategory(OrgCategoryDto categoryDto) {
        if (categoryRepository.existsByName(categoryDto.getName())) {
            throw new IllegalArgumentException("Category with this name already exists");
        }

        OrgCategory category = categoryMapper.toEntity(categoryDto);
        category = categoryRepository.save(category);
        return categoryMapper.toDto(category);
    }

    @Transactional(readOnly = true)
    @Override
    public OrgCategoryDto getCategoryById(Long id) {
        OrgCategory category = getCategoryEntityById(id);
        return categoryMapper.toDto(category);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<OrgCategoryDto> getAllCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable)
                .map(categoryMapper::toDto);
    }

    @Transactional
    @Override
    public OrgCategoryDto updateCategory(Long id, OrgCategoryDto categoryDto) {
        OrgCategory category = getCategoryEntityById(id);

        if (!category.getName().equals(categoryDto.getName()) &&
                categoryRepository.existsByName(categoryDto.getName())) {
            throw new IllegalArgumentException("Category with this name already exists");
        }

        category.setName(categoryDto.getName());
        category = categoryRepository.save(category);
        return categoryMapper.toDto(category);
    }

    @Transactional
    @Override
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsActiveById(id)) {
            throw new ResourceNotFoundException("Category not found with id: " + id);
        }
        categoryRepository.softDeleteById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public OrgCategory getCategoryEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }
}
