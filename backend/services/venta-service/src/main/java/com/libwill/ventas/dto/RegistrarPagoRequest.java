package com.libwill.ventas.dto;

import com.libwill.ventas.entity.MetodoPago;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RegistrarPagoRequest(
        @NotNull MetodoPago metodoPago,
        @NotNull @DecimalMin(value = "0.01") BigDecimal monto,
        @Size(max = 3) String moneda,
        @Size(max = 120) String referenciaOperacion,
        @Size(max = 500) String observacionCliente,
        @Size(max = 36) String operacionId
) {}
