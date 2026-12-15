package com.explam.kiemtradauvao.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ApplicationRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name must not exceed 150 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @NotBlank(message = "CV URL is required")
        @Size(max = 500, message = "CV URL must not exceed 500 characters")
        @Pattern(regexp = "^https?://.*", message = "CV URL must start with http:// or https://")
        String cvUrl
) {
}
