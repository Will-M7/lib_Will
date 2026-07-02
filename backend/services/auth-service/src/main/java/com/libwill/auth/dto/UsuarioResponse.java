package com.libwill.auth.dto;

import java.util.List;

public record UsuarioResponse(
        Long usuarioId,
        String username,
        String email,
        Boolean enabled,
        String nombres,
        String apellidos,
        List<String> roles,
        Long clienteId,
        List<Long> tiendaIds
) {}
