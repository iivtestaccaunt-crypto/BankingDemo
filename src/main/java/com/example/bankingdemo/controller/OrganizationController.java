package com.example.bankingdemo.controller;

import com.example.bankingdemo.Service.OrganizationService;
import com.example.bankingdemo.dto.OrganizationDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/organizations")
@Tag(name = "Organizations", description = "Bank organization / branch management")
public class OrganizationController {

    @Autowired
    private OrganizationService organizationService;

    @PostMapping
    @Operation(summary = "Create a new organization/branch")
    @ApiResponse(responseCode = "201", description = "Organization created")
    public ResponseEntity<OrganizationDto> createOrganization(@RequestBody OrganizationDto orgDto) {
        OrganizationDto created = organizationService.createOrganization(orgDto);
        return ResponseEntity.accepted().body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get organization by ID")
    public ResponseEntity<OrganizationDto> getOrganizationById(@PathVariable Long id) {
        OrganizationDto org = organizationService.getOrganizationById(id);
        return ResponseEntity.ok(org);
    }

    @GetMapping
    @Operation(summary = "Get all organizations with pagination")
    public ResponseEntity<Page<OrganizationDto>> getAllOrganizations(Pageable pageable) {
        Page<OrganizationDto> organizations = organizationService.getAllOrganizations(pageable);
        return ResponseEntity.ok(organizations);
    }

    @GetMapping("/parent/{parentId}")
    @Operation(summary = "Get organizations by parent ID")
    public ResponseEntity<Page<OrganizationDto>> getOrganizationsByParentId(
            @PathVariable Long parentId,
            Pageable pageable) {
        Page<OrganizationDto> organizations = organizationService.getOrganizationsByParentId(parentId, pageable);
        return ResponseEntity.ok(organizations);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update organization")
    public ResponseEntity<OrganizationDto> updateOrganization(
            @PathVariable Long id,
            @RequestBody OrganizationDto orgDto) {
        OrganizationDto updated = organizationService.updateOrganization(id, orgDto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete organization (soft delete)")
    public ResponseEntity<Void> deleteOrganization(@PathVariable Long id) {
        organizationService.deleteOrganization(id);
        return ResponseEntity.noContent().build();
    }
}
