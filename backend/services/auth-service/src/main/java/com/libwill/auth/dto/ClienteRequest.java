package com.libwill.auth.dto;

import com.libwill.auth.entity.TipoDocumento;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotNull(message = "El tipoDocumento es obligatorio")
        TipoDocumento tipoDocumento,

        @Size(max = 30, message = "El numeroDocumento no debe superar 30 caracteres")
        String numeroDocumento,

        @Size(max = 150, message = "Los nombres no deben superar 150 caracteres")
        String nombres,

        @Size(max = 150, message = "Los apellidos no deben superar 150 caracteres")
        String apellidos,

        @Size(max = 200, message = "La razonSocial no debe superar 200 caracteres")
        String razonSocial,

        @Size(max = 200, message = "El nombreComercial no debe superar 200 caracteres")
        String nombreComercial,

        @Size(max = 300, message = "La direccion no debe superar 300 caracteres")
        String direccion,

        @Email(message = "El email no tiene un formato valido")
        @Size(max = 180, message = "El email no debe superar 180 caracteres")
        String email,

        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 180, message = "El correo no debe superar 180 caracteres")
        String correo,

        @Size(max = 30, message = "El telefono no debe superar 30 caracteres")
        String telefono,

        Boolean activo
) {
    public String correoNormalizado() {
        return correo != null && !correo.isBlank() ? correo : email;
    }
}
