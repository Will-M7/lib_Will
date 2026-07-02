package com.libwill.tienda.service;

import com.libwill.tienda.dto.AuditoriaEventoRequest;
import com.libwill.tienda.dto.TerminalPosRequest;
import com.libwill.tienda.dto.TerminalPosResponse;
import com.libwill.tienda.entity.TerminalPos;
import com.libwill.tienda.exception.BusinessException;
import com.libwill.tienda.exception.ResourceNotFoundException;
import com.libwill.tienda.repository.TerminalPosRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TerminalPosService {

    private final TiendaService tiendaService;
    private final TerminalPosRepository terminalPosRepository;
    private final AuditoriaClientService auditoria;

    @Transactional(readOnly = true)
    public List<TerminalPosResponse> listar(Long tiendaId) {
        tiendaService.findEntity(tiendaId);
        return terminalPosRepository.findByTiendaIdOrderByIdAsc(tiendaId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TerminalPosResponse obtener(Long tiendaId, Long terminalId) {
        tiendaService.findEntity(tiendaId);
        TerminalPos terminal = terminalPosRepository.findByIdAndTiendaId(terminalId, tiendaId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe terminal " + terminalId + " para tienda " + tiendaId));
        return toResponse(terminal);
    }

    @Transactional
    public TerminalPosResponse crear(Long tiendaId, TerminalPosRequest request) {
        tiendaService.findEntity(tiendaId);
        if (terminalPosRepository.existsByTiendaIdAndCodigo(tiendaId, request.codigo())) {
            throw new BusinessException("Ya existe una terminal con codigo " + request.codigo() + " para la tienda " + tiendaId);
        }
        TerminalPos terminal = TerminalPos.builder()
                .tiendaId(tiendaId)
                .codigo(request.codigo())
                .nombre(request.nombre())
                .activo(request.activo() == null || request.activo())
                .build();
        TerminalPosResponse response = toResponse(terminalPosRepository.save(terminal));
        auditar("TERMINAL_CREADA", response, null);
        return response;
    }

    @Transactional
    public TerminalPosResponse registrarSync(Long tiendaId, Long terminalId) {
        tiendaService.findEntity(tiendaId);
        TerminalPos terminal = terminalPosRepository.findByIdAndTiendaId(terminalId, tiendaId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe terminal " + terminalId + " para tienda " + tiendaId));
        terminal.setUltimoSync(LocalDateTime.now());
        terminal.setActivo(true);
        TerminalPosResponse response = toResponse(terminalPosRepository.save(terminal));
        auditar("TERMINAL_SYNC_REGISTRADA", response, null);
        return response;
    }

    private TerminalPosResponse toResponse(TerminalPos terminal) {
        return new TerminalPosResponse(
                terminal.getId(),
                terminal.getTiendaId(),
                terminal.getCodigo(),
                terminal.getNombre(),
                terminal.getActivo(),
                terminal.getUltimoSync(),
                terminal.getCreatedAt(),
                terminal.getUpdatedAt()
        );
    }

    private void auditar(String accion, TerminalPosResponse terminal, String errorMensaje) {
        auditoria.registrar(new AuditoriaEventoRequest(
                "tienda-service",
                accion,
                "TerminalPos",
                String.valueOf(terminal.id()),
                null,
                null,
                null,
                terminal.tiendaId(),
                terminal.id(),
                null,
                null,
                null,
                null,
                null,
                "activo=" + terminal.activo(),
                errorMensaje == null ? "EXITOSO" : "FALLIDO",
                "{\"codigo\":\"" + terminal.codigo() + "\",\"nombre\":\"" + terminal.nombre() + "\"}",
                errorMensaje
        ));
    }
}
