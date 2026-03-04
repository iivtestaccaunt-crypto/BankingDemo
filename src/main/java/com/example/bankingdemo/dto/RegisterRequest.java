package com.example.bankingdemo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "PNFL is required")
    @Pattern(regexp = "^[0-9]{14}$", message = "PNFL must contain exactly 14 digits")
    private String pnfl;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@(gmail|yahoo)\\.com$",
            message = "Only Gmail or Yahoo emails are allowed")
    private String email;

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name too long")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name too long")
    private String lastName;

    @Size(max = 50, message = "Middle name too long")
    private String middleName;

    @Size(max = 20, message = "House number too long")
    private String houseNumber;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be 6-100 characters")
    private String password;

    private LocalDate birthDate;

    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;
}
