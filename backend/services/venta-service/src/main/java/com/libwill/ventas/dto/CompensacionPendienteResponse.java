package com.libwill.ventas.dto;

import com.libwill.ventas.entity.EstadoCompensacion;
import com.libwill.ventas.entity.TipoCompensacion;
import java.time.LocalDateTime;

public record CompensacionPendienteResponse(
        Long id,
        Long ventaId,
        String operacionId,
        String operacionOrigenId,
        String lineaId,
        Long productoId,
        Long tiendaId,
        Integer cantidad,
        TipoCompensacion tipo,
        EstadoCompensacion estado,
        Integer intentos,
        String errorMensaje,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaUltimoIntento,
        LocalDateTime fechaResolucion
) {}
