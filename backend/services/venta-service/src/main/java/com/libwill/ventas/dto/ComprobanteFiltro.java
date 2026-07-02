package com.libwill.ventas.dto;

import com.libwill.ventas.entity.EstadoComprobante;
import com.libwill.ventas.entity.TipoComprobante;
import java.time.LocalDateTime;

public record ComprobanteFiltro(
        TipoComprobante tipoComprobante,
        EstadoComprobante estadoComprobante,
        Long tiendaId,
        Long clienteId,
        LocalDateTime fechaDesde,
        LocalDateTime fechaHasta,
        String serie,
        String numero
) {}
