package com.libwill.auditoria.service;

import com.libwill.auditoria.dto.*;
import com.libwill.auditoria.entity.EventoAuditoria;
import com.libwill.auditoria.exception.ResourceNotFoundException;
import com.libwill.auditoria.repository.EventoAuditoriaRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventoAuditoriaService {
    private final EventoAuditoriaRepository repository;

    @Transactional
    public EventoAuditoriaResponse crear(EventoAuditoriaRequest request) {
        EventoAuditoria evento = EventoAuditoria.builder()
                .fechaHora(LocalDateTime.now())
                .servicioOrigen(request.servicioOrigen())
                .accion(request.accion())
                .entidad(request.entidad())
                .entidadId(request.entidadId())
                .usuarioId(request.usuarioId())
                .username(request.username())
                .roles(request.roles())
                .tiendaId(request.tiendaId())
                .terminalId(request.terminalId())
                .clienteId(request.clienteId())
                .operacionId(request.operacionId())
                .canal(request.canal())
                .ip(request.ip())
                .estadoAnterior(request.estadoAnterior())
                .estadoNuevo(request.estadoNuevo())
                .resultado(request.resultado())
                .detalleJson(request.detalleJson())
                .errorMensaje(request.errorMensaje())
                .build();
        return toResponse(repository.save(evento));
    }

    @Transactional(readOnly = true)
    public Page<EventoAuditoriaResponse> buscar(EventoAuditoriaFiltro filtro, Pageable pageable) {
        return repository.findAll(spec(filtro), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public EventoAuditoriaResponse obtener(Long id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Evento de auditoria no encontrado con id " + id));
    }

    private Specification<EventoAuditoria> spec(EventoAuditoriaFiltro f) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (f.fechaDesde() != null) predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("fechaHora"), f.fechaDesde()));
            if (f.fechaHasta() != null) predicates = cb.and(predicates, cb.lessThanOrEqualTo(root.get("fechaHora"), f.fechaHasta()));
            if (f.servicioOrigen() != null) predicates = cb.and(predicates, cb.equal(root.get("servicioOrigen"), f.servicioOrigen()));
            if (f.accion() != null) predicates = cb.and(predicates, cb.equal(root.get("accion"), f.accion()));
            if (f.entidad() != null) predicates = cb.and(predicates, cb.equal(root.get("entidad"), f.entidad()));
            if (f.entidadId() != null) predicates = cb.and(predicates, cb.equal(root.get("entidadId"), f.entidadId()));
            if (f.usuarioId() != null) predicates = cb.and(predicates, cb.equal(root.get("usuarioId"), f.usuarioId()));
            if (f.tiendaId() != null) predicates = cb.and(predicates, cb.equal(root.get("tiendaId"), f.tiendaId()));
            if (f.clienteId() != null) predicates = cb.and(predicates, cb.equal(root.get("clienteId"), f.clienteId()));
            if (f.operacionId() != null) predicates = cb.and(predicates, cb.equal(root.get("operacionId"), f.operacionId()));
            if (f.resultado() != null) predicates = cb.and(predicates, cb.equal(root.get("resultado"), f.resultado()));
            return predicates;
        };
    }

    private EventoAuditoriaResponse toResponse(EventoAuditoria e) {
        return new EventoAuditoriaResponse(e.getId(), e.getFechaHora(), e.getServicioOrigen(), e.getAccion(), e.getEntidad(),
                e.getEntidadId(), e.getUsuarioId(), e.getUsername(), e.getRoles(), e.getTiendaId(), e.getTerminalId(),
                e.getClienteId(), e.getOperacionId(), e.getCanal(), e.getIp(), e.getEstadoAnterior(), e.getEstadoNuevo(),
                e.getResultado(), e.getDetalleJson(), e.getErrorMensaje());
    }
}
