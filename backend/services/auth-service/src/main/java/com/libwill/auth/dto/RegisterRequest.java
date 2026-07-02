package com.libwill.auth.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
    @NotBlank String username,
    @Email @NotBlank String email,
    @NotBlank @Size(min = 6) String password,
    String nombres,
    String apellidos
) {}
