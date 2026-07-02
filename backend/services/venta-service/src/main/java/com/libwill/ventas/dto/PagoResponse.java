package com.libwill.ventas.dto;

import com.libwill.ventas.entity.EstadoPago;
import com.libwill.ventas.entity.MetodoPago;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(
        Long id,
        Long ventaId,
        Long clienteId,
        Long tiendaId,
        MetodoPago metodoPago,
        EstadoPago estadoPago,
        BigDecimal monto,
        String moneda,
        String referenciaOperacion,
        String observacionCliente,
        String observacionRevision,
        String comprobanteArchivoNombre,
        String comprobanteContentType,
        Long comprobanteTamanoBytes,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaSubidaComprobante,
        LocalDateTime fechaRevision,
        Long revisadoPorUsuarioId,
        String revisadoPorUsername,
        String operacionId,
        Boolean activo
) {}
