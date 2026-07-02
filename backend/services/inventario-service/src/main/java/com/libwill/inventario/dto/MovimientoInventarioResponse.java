package com.libwill.inventario.dto;

import com.libwill.inventario.entity.TipoMovimiento;
import java.time.LocalDateTime;

public record MovimientoInventarioResponse(
        Long id,
        Long productoId,
        Long tiendaId,
        String operacionId,
        String lineaId,
        TipoMovimiento tipoMovimiento,
        Integer cantidad,
        Integer stockAnterior,
        Integer stockNuevo,
        String motivo,
        String referencia,
        LocalDateTime fechaMovimiento
) {
}
