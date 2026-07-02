package com.libwill.ventas.dto;

public record StockResponse(Long id, Long productoId, Long tiendaId, Integer cantidadDisponible, Integer cantidadReservada, Integer disponibilidadEfectiva, Integer stockMinimo, Boolean activo) {}
