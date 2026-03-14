package com.example.bankingdemo.enums;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public enum Role {

    USER(
            Set.of(
                    Permissions.ACCOUNT_READ,
                    Permissions.ACCOUNT_WRITE,
                    Permissions.CARD_READ,
                    Permissions.TRANSACTION_READ
            )
    ),
    ADMIN(
            Set.of(
                    Permissions.values()
            )
    );

    private final Set<Permissions> permissions;

    Role(Set<Permissions> permissions) {
        this.permissions = permissions;
    }

    public List<SimpleGrantedAuthority> getAuthorities() {
        var authorities = permissions.stream()
                .map(p -> new SimpleGrantedAuthority(p.name()))
                .collect(Collectors.toList());

        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));
        return authorities;
    }

    public Set<String> getPermissionNames() {
        return permissions.stream()
                .map(Permissions::name)
                .collect(Collectors.toSet());
    }
}
