package com.libwill.ventas.dto;
import com.libwill.ventas.entity.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import java.util.List;
public record CrearVentaRapidaRequest(@NotNull Long tiendaId,@NotNull TipoComprobante tipoComprobante,@NotNull MetodoPago metodoPago,@NotNull @Valid ClienteInvitadoRequest clienteInvitado,@NotEmpty List<@Valid CrearVentaItemRequest> items) {}
