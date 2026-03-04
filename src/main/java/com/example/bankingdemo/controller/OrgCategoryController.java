package com.example.bankingdemo.controller;

import com.example.bankingdemo.Service.OrgCategoryService;
import com.example.bankingdemo.dto.OrgCategoryDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/org-categories")
@Tag(name = "OrgCategories", description = "Organization category management")
public class OrgCategoryController {

    @Autowired
    private OrgCategoryService orgCategoryService;

    @PostMapping
    @Operation(summary = "Create a new organization category")
    @ApiResponse(responseCode = "201", description = "Category created")
    public ResponseEntity<OrgCategoryDto> createCategory(@RequestBody OrgCategoryDto catDto) {
        OrgCategoryDto created = orgCategoryService.createCategory(catDto);
        return ResponseEntity.accepted().body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<OrgCategoryDto> getCategoryById(@PathVariable Long id) {
        OrgCategoryDto cat = orgCategoryService.getCategoryById(id);
        return ResponseEntity.ok(cat);
    }

    @GetMapping
    @Operation(summary = "Get all categories with pagination")
    public ResponseEntity<Page<OrgCategoryDto>> getAllCategories(Pageable pageable) {
        Page<OrgCategoryDto> categories = orgCategoryService.getAllCategories(pageable);
        return ResponseEntity.ok(categories);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update organization category")
    public ResponseEntity<OrgCategoryDto> updateCategory(
            @PathVariable Long id,
            @RequestBody OrgCategoryDto catDto) {
        OrgCategoryDto updated = orgCategoryService.updateCategory(id, catDto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete organization category (soft delete)")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        orgCategoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
