package com.libwill.ventas.dto;

public record ReintentoCompensacionesResponse(
        int candidatas,
        int reintentadas,
        int resueltas,
        int fallidas,
        int omitidasPorBackoff,
        int omitidasPorMaxIntentos
) {}
