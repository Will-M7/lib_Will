package com.libwill.ventas.dto;

import com.libwill.ventas.entity.EstadoVenta;
import com.libwill.ventas.entity.CanalVenta;
import com.libwill.ventas.entity.EstadoPago;
import com.libwill.ventas.entity.MetodoPago;
import com.libwill.ventas.entity.TipoCliente;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaResponse(Long id, String operacionId, Long clienteId, Long tiendaId, Long terminalId, Long vendedorId, Long vendedorAsignadoId, Long creadoPorUsuarioId, TipoCliente tipoCliente, String codigoSeguimiento, LocalDateTime fechaVenta, CanalVenta canalVenta, EstadoPago estadoPago, LocalDateTime fechaPago, LocalDateTime fechaExpiracionReserva, BigDecimal subtotal, BigDecimal igv, BigDecimal total, MetodoPago metodoPago, EstadoVenta estado, String observacion, List<VentaItemResponse> items) {}
