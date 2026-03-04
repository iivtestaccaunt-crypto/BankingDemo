package com.example.bankingdemo.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "org_categories")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrgCategory extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @ManyToMany(mappedBy = "categories")
    private Set<Organizations> organizations = new HashSet<>();
}
