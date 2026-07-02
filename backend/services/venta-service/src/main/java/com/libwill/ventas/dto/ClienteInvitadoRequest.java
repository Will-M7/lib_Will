package com.libwill.ventas.dto;
import jakarta.validation.constraints.*;
public record ClienteInvitadoRequest(@NotBlank @Size(max=180) String nombres,@Size(max=30) String telefono,@Email @Size(max=180) String email,@Size(max=30) String documento) {}
