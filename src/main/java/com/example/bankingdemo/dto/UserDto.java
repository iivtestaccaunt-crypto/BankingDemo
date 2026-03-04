package com.example.bankingdemo.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDto {

    private Long id;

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

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be 6-100 characters")
    private String password;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;

    @JsonIgnore
    private String verificationToken;

    @JsonIgnore
    private LocalDateTime verificationTokenExpiry;

    private boolean emailVerified;

    private boolean enabled;

    @NotNull(message = "Role is required")
    private String role; // "USER", "TILLER", "ADMIN"

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @JsonIgnore
    private LocalDateTime deletedAt; // soft delete
}
