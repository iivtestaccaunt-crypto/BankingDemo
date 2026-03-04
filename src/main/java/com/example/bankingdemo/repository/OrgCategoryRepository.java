package com.example.bankingdemo.repository;

import com.example.bankingdemo.Entity.OrgCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrgCategoryRepository extends JpaRepository<OrgCategory, Long> {

    boolean existsByName(String name);

    @Modifying
    @Query("UPDATE OrgCategory oc SET oc.deletedAt = CURRENT_TIMESTAMP WHERE oc.id = :id")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(oc) > 0 THEN true ELSE false END FROM OrgCategory oc WHERE oc.id = :id AND oc.deletedAt IS NULL")
    boolean existsActiveById(@Param("id") Long id);
}
