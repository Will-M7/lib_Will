package com.libwill.auth.dto;
import com.libwill.auth.entity.EstadoAsistencia;
import java.time.*;
public record AsistenciaResponse(Long id,Long usuarioId,Long tiendaId,LocalDate fecha,LocalDateTime horaEntrada,LocalDateTime horaSalida,EstadoAsistencia estado,Long duracionMinutos) {}
