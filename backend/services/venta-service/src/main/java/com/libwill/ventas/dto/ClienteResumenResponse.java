package com.libwill.ventas.dto;

public record ClienteResumenResponse(Long id, String tipoDocumento, String numeroDocumento, String nombres, String apellidos, String razonSocial, String email, String telefono, Boolean activo) {}
