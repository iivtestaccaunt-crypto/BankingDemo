package com.example.bankingdemo.Entity;

import jakarta.persistence.*;
import lombok.*;import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "organizations")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Organizations extends BaseEntity {

    @Column(nullable = false)
    private String name;

    private Long parentId;

    @ManyToMany
    @JoinTable(
            name = "organization_categories",
            joinColumns = @JoinColumn(name = "organization_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<OrgCategory> categories = new HashSet<>();
}
