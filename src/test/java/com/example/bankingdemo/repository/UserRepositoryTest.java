package com.example.bankingdemo.repository;

import com.example.bankingdemo.Entity.User;
import com.example.bankingdemo.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void softDeleteMarksUserInactive() {
        User user = User.builder()
                .pnfl("12345678901234")
                .email("repo-test@gmail.com")
                .password("encoded-password")
                .firstName("Repo")
                .lastName("Test")
                .birthDate(LocalDate.of(2000, 1, 1))
                .houseNumber("11A")
                .role(Role.USER)
                .build();

        User saved = userRepository.saveAndFlush(user);
        assertTrue(userRepository.existsActiveById(saved.getId()));

        userRepository.softDeleteById(saved.getId());
        userRepository.flush();

        assertFalse(userRepository.existsActiveById(saved.getId()));
    }
}
