package com.libwill.inventario.dto;

public record StockResponse(
        Long id,
        Long productoId,
        Long tiendaId,
        Integer cantidadDisponible,
        Integer cantidadReservada,
        Integer disponibilidadEfectiva,
        Integer stockMinimo,
        Boolean activo,
        ProductoResumenResponse producto
) {
}
