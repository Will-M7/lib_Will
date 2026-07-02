package com.libwill.tienda.service;

import com.libwill.tienda.dto.AuditoriaEventoRequest;
import com.libwill.tienda.dto.EstadoTiendaRequest;
import com.libwill.tienda.dto.OnlineRequest;
import com.libwill.tienda.dto.TiendaRequest;
import com.libwill.tienda.dto.TiendaResponse;
import com.libwill.tienda.entity.EstadoTienda;
import com.libwill.tienda.entity.Tienda;
import com.libwill.tienda.exception.BusinessException;
import com.libwill.tienda.exception.ResourceNotFoundException;
import com.libwill.tienda.repository.TiendaRepository;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;

@Service
@RequiredArgsConstructor
public class TiendaService {

    private final TiendaRepository tiendaRepository;
    private final AuditoriaClientService auditoria;

    @Transactional(readOnly = true)
    public List<TiendaResponse> listar() {
        return tiendaRepository.findAll().stream()
                .sorted(Comparator.comparing(Tienda::getId))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TiendaResponse> listar(Authentication authentication, TiendaScopeService scope) {
        if (scope.admin(authentication)) return listar();
        return tiendaRepository.findAllById(scope.tiendas(authentication)).stream()
                .sorted(Comparator.comparing(Tienda::getId)).map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TiendaResponse obtener(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public TiendaResponse obtenerPorCodigo(String codigo) {
        return tiendaRepository.findByCodigo(codigo)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No existe tienda con codigo " + codigo));
    }

    @Transactional
    public TiendaResponse crear(TiendaRequest request) {
        if (tiendaRepository.existsByCodigo(request.codigo())) {
            throw new BusinessException("Ya existe una tienda con codigo " + request.codigo());
        }
        Tienda tienda = new Tienda();
        applyRequest(tienda, request);
        TiendaResponse response = toResponse(tiendaRepository.save(tienda));
        auditar("TIENDA_CREADA", response, null, response.estado().name(), null);
        return response;
    }

    @Transactional
    public TiendaResponse actualizar(Long id, TiendaRequest request) {
        Tienda tienda = findEntity(id);
        if (!tienda.getCodigo().equals(request.codigo()) && tiendaRepository.existsByCodigo(request.codigo())) {
            throw new BusinessException("Ya existe una tienda con codigo " + request.codigo());
        }
        applyRequest(tienda, request);
        TiendaResponse response = toResponse(tiendaRepository.save(tienda));
        auditar("TIENDA_ACTUALIZADA", response, null, response.estado().name(), null);
        return response;
    }

    @Transactional
    public TiendaResponse cambiarEstado(Long id, EstadoTiendaRequest request) {
        Tienda tienda = findEntity(id);
        EstadoTienda estadoAnterior = tienda.getEstado();
        tienda.setEstado(request.estado());
        if (request.estado() == EstadoTienda.OFFLINE) {
            tienda.setAtiendeOnline(false);
        } else if (request.atiendeOnline() != null) {
            tienda.setAtiendeOnline(request.atiendeOnline());
        }
        TiendaResponse response = toResponse(tiendaRepository.save(tienda));
        auditar("TIENDA_ESTADO_ACTUALIZADO", response, estadoAnterior.name(), response.estado().name(), null);
        return response;
    }

    @Transactional
    public TiendaResponse marcarOnline(Long id, OnlineRequest request) {
        Tienda tienda = findEntity(id);
        EstadoTienda estadoAnterior = tienda.getEstado();
        tienda.setEstado(EstadoTienda.ACTIVA);
        tienda.setAtiendeOnline(request == null || request.atiendeOnline() == null || request.atiendeOnline());
        TiendaResponse response = toResponse(tiendaRepository.save(tienda));
        auditar("TIENDA_ONLINE", response, estadoAnterior.name(), response.estado().name(), null);
        return response;
    }

    @Transactional
    public TiendaResponse marcarOffline(Long id) {
        Tienda tienda = findEntity(id);
        EstadoTienda estadoAnterior = tienda.getEstado();
        tienda.setEstado(EstadoTienda.OFFLINE);
        tienda.setAtiendeOnline(false);
        TiendaResponse response = toResponse(tiendaRepository.save(tienda));
        auditar("TIENDA_OFFLINE", response, estadoAnterior.name(), response.estado().name(), null);
        return response;
    }

    Tienda findEntity(Long id) {
        return tiendaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe tienda con id " + id));
    }

    private void applyRequest(Tienda tienda, TiendaRequest request) {
        tienda.setCodigo(request.codigo());
        tienda.setNombre(request.nombre());
        tienda.setDireccion(request.direccion());
        tienda.setUbigeo(request.ubigeo());
        tienda.setDepartamento(request.departamento());
        tienda.setProvincia(request.provincia());
        tienda.setDistrito(request.distrito());
        tienda.setLatitud(request.latitud());
        tienda.setLongitud(request.longitud());
        tienda.setTelefono(request.telefono());
        tienda.setCorreo(request.correo());
        tienda.setEstado(request.estado() == null ? EstadoTienda.ACTIVA : request.estado());
        tienda.setAtiendeOnline(resolveAtiendeOnline(request.estado(), request.atiendeOnline()));
        tienda.setPermiteVentaOffline(Boolean.TRUE.equals(request.permiteVentaOffline()));
    }

    private boolean resolveAtiendeOnline(EstadoTienda estado, Boolean atiendeOnline) {
        if (estado == EstadoTienda.OFFLINE) {
            return false;
        }
        return atiendeOnline == null || atiendeOnline;
    }

    private TiendaResponse toResponse(Tienda tienda) {
        return new TiendaResponse(
                tienda.getId(),
                tienda.getCodigo(),
                tienda.getNombre(),
                tienda.getDireccion(),
                tienda.getUbigeo(),
                tienda.getDepartamento(),
                tienda.getProvincia(),
                tienda.getDistrito(),
                tienda.getLatitud(),
                tienda.getLongitud(),
                tienda.getTelefono(),
                tienda.getCorreo(),
                tienda.getEstado(),
                tienda.getAtiendeOnline(),
                tienda.getPermiteVentaOffline(),
                tienda.getCreatedAt(),
                tienda.getUpdatedAt()
        );
    }

    private void auditar(String accion, TiendaResponse tienda, String estadoAnterior, String estadoNuevo, String errorMensaje) {
        auditoria.registrar(new AuditoriaEventoRequest(
                "tienda-service",
                accion,
                "Tienda",
                String.valueOf(tienda.id()),
                null,
                null,
                null,
                tienda.id(),
                null,
                null,
                null,
                null,
                null,
                estadoAnterior,
                estadoNuevo,
                errorMensaje == null ? "EXITOSO" : "FALLIDO",
                "{\"codigo\":\"" + tienda.codigo() + "\",\"nombre\":\"" + tienda.nombre() + "\"}",
                errorMensaje
        ));
    }
}
