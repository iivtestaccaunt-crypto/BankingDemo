package com.example.bankingdemo.repository;

import com.example.bankingdemo.Entity.Organizations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organizations, Long> {

    Optional<Organizations> findByName(String name);

    Page<Organizations> findByParentId(Long parentId, Pageable pageable);

    List<Organizations> findByCategoriesId(Long categoryId);

    @Modifying
    @Query("UPDATE Organizations o SET o.deletedAt = CURRENT_TIMESTAMP WHERE o.id = :id")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END FROM Organizations o WHERE o.id = :id AND o.deletedAt IS NULL")
    boolean existsActiveById(@Param("id") Long id);
}
