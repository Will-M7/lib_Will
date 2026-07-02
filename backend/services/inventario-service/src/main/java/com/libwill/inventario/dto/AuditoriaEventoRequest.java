package com.libwill.inventario.dto;

public record AuditoriaEventoRequest(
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
        String resultado,
        String detalleJson,
        String errorMensaje
) {}
