package com.libwill.delivery.dto;
import jakarta.validation.constraints.Size;
public record FallarDeliveryRequest(@Size(max=300) String motivo) {}
