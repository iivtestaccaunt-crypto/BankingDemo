package com.example.bankingdemo.mapper;

import com.example.bankingdemo.Entity.User;
import com.example.bankingdemo.dto.UserDto;
import com.example.bankingdemo.enums.Role;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) return null;

        return UserDto.builder()
                .id(user.getId())
                .pnfl(user.getPnfl())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .middleName(user.getMiddleName())
                .houseNumber(user.getHouseNumber())
                .enabled(user.isEnabled())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public User toEntity(UserDto dto) {
        if (dto == null) return null;

        User user = new User();
        user.setPnfl(dto.getPnfl());
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setMiddleName(dto.getMiddleName());
        user.setHouseNumber(dto.getHouseNumber());
        user.setRole(Role.valueOf(dto.getRole()));
        return user;
    }
}
