package com.libwill.auditoria.dto;

import com.libwill.auditoria.entity.ResultadoAuditoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EventoAuditoriaRequest(
        @NotBlank String servicioOrigen,
        @NotBlank String accion,
        @NotBlank String entidad,
        String entidadId,
        Long usuarioId,
        String username,
        String roles,
        Long tiendaId,
        Long terminalId,
        Long clienteId,
        String operacionId,
        String canal,
        String ip,
        String estadoAnterior,
        String estadoNuevo,
        @NotNull ResultadoAuditoria resultado,
        String detalleJson,
        String errorMensaje
) {}
