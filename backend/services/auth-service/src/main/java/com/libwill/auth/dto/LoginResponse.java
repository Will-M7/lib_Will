package com.libwill.auth.dto;

import java.util.List;

public record LoginResponse(
        String accessToken,
        String tokenType,
        String username,
        List<String> roles,
        Long expiresIn,
        Long usuarioId,
        Long clienteId,
        List<Long> tiendaIds
) {}
