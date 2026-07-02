package com.libwill.tienda.service;

import com.libwill.tienda.dto.AuditoriaEventoRequest;
import com.libwill.tienda.dto.ZonaCoberturaRequest;
import com.libwill.tienda.dto.ZonaCoberturaResponse;
import com.libwill.tienda.entity.ZonaCobertura;
import com.libwill.tienda.exception.ResourceNotFoundException;
import com.libwill.tienda.repository.ZonaCoberturaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ZonaCoberturaService {

    private final TiendaService tiendaService;
    private final ZonaCoberturaRepository zonaCoberturaRepository;
    private final AuditoriaClientService auditoria;

    @Transactional(readOnly = true)
    public List<ZonaCoberturaResponse> listar(Long tiendaId) {
        tiendaService.findEntity(tiendaId);
        return zonaCoberturaRepository.findByTiendaIdOrderByIdAsc(tiendaId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ZonaCoberturaResponse crear(Long tiendaId, ZonaCoberturaRequest request) {
        tiendaService.findEntity(tiendaId);
        ZonaCobertura zona = ZonaCobertura.builder()
                .tiendaId(tiendaId)
                .departamento(request.departamento())
                .provincia(request.provincia())
                .distrito(request.distrito())
                .costoEnvio(request.costoEnvio())
                .tiempoEstimadoMin(request.tiempoEstimadoMin())
                .activo(request.activo() == null || request.activo())
                .build();
        ZonaCoberturaResponse response = toResponse(zonaCoberturaRepository.save(zona));
        auditar("ZONA_CREADA", response, null);
        return response;
    }

    @Transactional
    public void eliminar(Long tiendaId, Long zonaId) {
        tiendaService.findEntity(tiendaId);
        ZonaCobertura zona = zonaCoberturaRepository.findByIdAndTiendaId(zonaId, tiendaId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe zona " + zonaId + " para tienda " + tiendaId));
        zonaCoberturaRepository.delete(zona);
    }

    private ZonaCoberturaResponse toResponse(ZonaCobertura zona) {
        return new ZonaCoberturaResponse(
                zona.getId(),
                zona.getTiendaId(),
                zona.getDepartamento(),
                zona.getProvincia(),
                zona.getDistrito(),
                zona.getCostoEnvio(),
                zona.getTiempoEstimadoMin(),
                zona.getActivo()
        );
    }

    private void auditar(String accion, ZonaCoberturaResponse zona, String errorMensaje) {
        auditoria.registrar(new AuditoriaEventoRequest(
                "tienda-service",
                accion,
                "ZonaCobertura",
                String.valueOf(zona.id()),
                null,
                null,
                null,
                zona.tiendaId(),
                null,
                null,
                null,
                null,
                null,
                null,
                "activo=" + zona.activo(),
                errorMensaje == null ? "EXITOSO" : "FALLIDO",
                "{\"departamento\":\"" + zona.departamento() + "\",\"provincia\":\"" + zona.provincia() + "\",\"distrito\":\"" + zona.distrito() + "\"}",
                errorMensaje
        ));
    }
}
