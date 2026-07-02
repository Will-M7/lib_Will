package com.libwill.delivery.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record UbicacionRequest(@NotNull @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitud,@NotNull @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitud) {}
