package com.libwill.ventas.dto;

import com.libwill.ventas.entity.EstadoComprobante;
import com.libwill.ventas.entity.TipoComprobante;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ComprobanteResponse(
        Long id,
        Long ventaId,
        Long clienteId,
        Long tiendaId,
        Long terminalId,
        TipoComprobante tipoComprobante,
        EstadoComprobante estadoComprobante,
        String serie,
        String numero,
        Long correlativo,
        String moneda,
        BigDecimal subtotal,
        BigDecimal igv,
        BigDecimal total,
        LocalDateTime fechaEmision,
        LocalDateTime fechaAnulacion,
        String motivoAnulacion,
        String clienteTipoDocumento,
        String clienteNumeroDocumento,
        String clienteNombre,
        String clienteDireccion,
        String rucEmpresa,
        String razonSocialEmpresa,
        String direccionEmpresa,
        String hashInterno,
        String operacionId,
        Boolean activo,
        List<ComprobanteDetalleResponse> detalles
) {}
