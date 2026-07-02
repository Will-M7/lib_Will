package com.libwill.auditoria.dto;

import com.libwill.auditoria.entity.ResultadoAuditoria;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public record EventoAuditoriaFiltro(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaDesde,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHasta,
        String servicioOrigen,
        String accion,
        String entidad,
        String entidadId,
        Long usuarioId,
        Long tiendaId,
        Long clienteId,
        String operacionId,
        ResultadoAuditoria resultado
) {}
