package com.libwill.inventario.dto;

public record ProductoTiendaResponse(Long productoId, String nombre, String sku, Long tiendaId,
        Integer cantidadDisponible, Integer cantidadReservada, Integer disponibilidadEfectiva,
        Boolean activoEnTienda, Boolean visibleEnTienda) {}
