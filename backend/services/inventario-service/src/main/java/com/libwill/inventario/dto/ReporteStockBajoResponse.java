package com.libwill.inventario.dto;

public record ReporteStockBajoResponse(
        Long stockId,
        Long tiendaId,
        Long productoId,
        Integer cantidadDisponible,
        Integer cantidadReservada,
        Integer stockMinimo,
        Integer disponibilidadEfectiva,
        Boolean activo
) {}
