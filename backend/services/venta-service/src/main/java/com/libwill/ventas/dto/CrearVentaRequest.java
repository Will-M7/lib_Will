package com.libwill.ventas.dto;

import com.libwill.ventas.entity.MetodoPago;
import com.libwill.ventas.entity.CanalVenta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CrearVentaRequest(
        @Size(max = 36, message = "El operacionId no debe superar 36 caracteres") String operacionId,
        CanalVenta canalVenta,
        @NotNull(message = "El tiendaId es obligatorio") Long tiendaId,
        Long terminalId,
        Long clienteId,
        @NotNull(message = "El metodoPago es obligatorio") MetodoPago metodoPago,
        @Size(max = 400, message = "La observacion no debe superar 400 caracteres") String observacion,
        @NotEmpty(message = "La venta debe tener al menos un item") List<@Valid CrearVentaItemRequest> items
) {
    public CrearVentaRequest(String operacionId, Long tiendaId, Long terminalId, Long clienteId, MetodoPago metodoPago, String observacion, List<CrearVentaItemRequest> items) {
        this(operacionId, CanalVenta.FISICA, tiendaId, terminalId, clienteId, metodoPago, observacion, items);
    }
}
