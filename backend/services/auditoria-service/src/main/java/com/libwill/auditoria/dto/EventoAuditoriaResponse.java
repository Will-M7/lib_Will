package com.libwill.auditoria.dto;

import com.libwill.auditoria.entity.ResultadoAuditoria;
import java.time.LocalDateTime;

public record EventoAuditoriaResponse(
        Long id,
        LocalDateTime fechaHora,
        String servicioOrigen,
        String accion,
        String entidad,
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
        ResultadoAuditoria resultado,
        String detalleJson,
        String errorMensaje
) {}
