package com.ezra_anotida.invoice_maker.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 12, max = 72)
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Password must contain a letter and a number")
        String password,
        @NotBlank @Size(max = 150) String organizationName,
        @Size(max = 100)
        @Pattern(regexp = "^[a-zA-Z0-9-]*$", message = "Organization slug can only contain letters, numbers and hyphens")
        String organizationSlug
) { }
