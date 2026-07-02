package com.libwill.ventas.dto;

import com.libwill.ventas.entity.EstadoPago;
import com.libwill.ventas.entity.MetodoPago;
import java.time.LocalDateTime;

public record PagoFiltro(
        EstadoPago estadoPago,
        MetodoPago metodoPago,
        Long tiendaId,
        Long clienteId,
        Long ventaId,
        LocalDateTime fechaDesde,
        LocalDateTime fechaHasta
) {}
