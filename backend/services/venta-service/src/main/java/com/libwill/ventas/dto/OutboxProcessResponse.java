package com.libwill.ventas.dto;

public record OutboxProcessResponse(
        int pendientes,
        int procesados,
        int fallidos
) {}
