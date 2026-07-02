package com.libwill.ventas.dto;

import java.util.List;

public record VentaDetalleResponse(VentaResponse venta, ClienteResumenResponse cliente, List<ProductoResumenResponse> productos, List<String> advertencias) {}
