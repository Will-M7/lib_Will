package com.libwill.auth.service;

import com.libwill.auth.dto.AuditoriaEventoRequest;
import com.libwill.auth.dto.ClienteRequest;
import com.libwill.auth.dto.ClienteResponse;
import com.libwill.auth.dto.ValidarDocumentoRequest;
import com.libwill.auth.dto.ValidarDocumentoResponse;
import com.libwill.auth.entity.Cliente;
import com.libwill.auth.entity.TipoDocumento;
import com.libwill.auth.exception.BusinessException;
import com.libwill.auth.exception.ResourceNotFoundException;
import com.libwill.auth.repository.ClienteRepository;
import com.libwill.auth.security.UsuarioAutenticado;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final AuditoriaClientService auditoria;

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return toResponse(buscarEntidad(id));
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id, Authentication authentication) {
        Cliente cliente = buscarEntidad(id);
        validarAlcanceCliente(cliente, UsuarioAutenticado.from(authentication));
        return toResponse(cliente);
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorDocumento(TipoDocumento tipoDocumento, String numeroDocumento) {
        String documento = normalizarDocumento(tipoDocumento, numeroDocumento);
        return clienteRepository.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, documento)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con documento " + tipoDocumento + " " + documento));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        String documento = validarYNormalizarDocumento(request.tipoDocumento(), request.numeroDocumento());
        validarDocumentoUnico(request.tipoDocumento(), documento, null);

        Cliente cliente = Cliente.builder()
                .tipoDocumento(request.tipoDocumento())
                .numeroDocumento(documento)
                .nombres(request.nombres())
                .apellidos(request.apellidos())
                .razonSocial(request.razonSocial())
                .nombreComercial(request.nombreComercial())
                .direccion(request.direccion())
                .correo(request.correoNormalizado())
                .telefono(request.telefono())
                .activo(request.activo() == null ? Boolean.TRUE : request.activo())
                .build();
        ClienteResponse response = toResponse(clienteRepository.save(cliente));
        auditoria.registrar(evento(
                "CLIENTE_CREADO",
                "Cliente",
                String.valueOf(response.id()),
                null,
                null,
                null,
                response.id(),
                "EXITOSO",
                "{\"tipoDocumento\":\"" + response.tipoDocumento() + "\",\"numeroDocumento\":\"" + response.numeroDocumento() + "\"}",
                null
        ));
        return response;
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscarEntidad(id);
        String documento = validarYNormalizarDocumento(request.tipoDocumento(), request.numeroDocumento());
        validarDocumentoUnico(request.tipoDocumento(), documento, id);

        cliente.setTipoDocumento(request.tipoDocumento());
        cliente.setNumeroDocumento(documento);
        cliente.setNombres(request.nombres());
        cliente.setApellidos(request.apellidos());
        cliente.setRazonSocial(request.razonSocial());
        cliente.setNombreComercial(request.nombreComercial());
        cliente.setDireccion(request.direccion());
        cliente.setCorreo(request.correoNormalizado());
        cliente.setTelefono(request.telefono());
        cliente.setActivo(request.activo() == null ? cliente.getActivo() : request.activo());
        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse desactivar(Long id) {
        Cliente cliente = buscarEntidad(id);
        cliente.setActivo(Boolean.FALSE);
        return toResponse(clienteRepository.save(cliente));
    }

    public ValidarDocumentoResponse validarDocumento(ValidarDocumentoRequest request) {
        String documento;
        try {
            documento = validarYNormalizarDocumento(request.tipoDocumento(), request.numeroDocumento());
        } catch (BusinessException exception) {
            return new ValidarDocumentoResponse(
                    request.tipoDocumento(),
                    request.numeroDocumento(),
                    false,
                    exception.getMessage()
            );
        }
        String mensaje = request.tipoDocumento() == TipoDocumento.CONSUMIDOR_FINAL
                ? "Consumidor final no requiere documento"
                : "Documento valido";
        return new ValidarDocumentoResponse(request.tipoDocumento(), documento, true, mensaje);
    }

    private Cliente buscarEntidad(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id " + id));
    }

    private void validarAlcanceCliente(Cliente cliente, UsuarioAutenticado usuario) {
        if (!usuario.autenticado() || usuario.admin() || usuario.adminTienda() || usuario.internal()) {
            return;
        }
        if (usuario.cliente()) {
            if (usuario.clienteId() == null) {
                throw new AccessDeniedException("El usuario cliente no tiene clienteId asociado");
            }
            if (!usuario.clienteId().equals(cliente.getId())) {
                auditoria.registrar(evento(
                        "CLIENTE_CONSULTA_RECHAZADA",
                        "Cliente",
                        String.valueOf(cliente.getId()),
                        null,
                        null,
                        "ROLE_CLIENTE",
                        usuario.clienteId(),
                        "RECHAZADO",
                        "{\"clienteSolicitado\":" + cliente.getId() + ",\"clienteAutenticado\":" + usuario.clienteId() + "}",
                        "El cliente autenticado solo puede consultar su propio cliente"
                ));
                throw new AccessDeniedException("El cliente autenticado solo puede consultar su propio cliente");
            }
            return;
        }
        throw new AccessDeniedException("No tiene permisos para consultar el cliente");
    }

    private void validarDocumentoUnico(TipoDocumento tipo, String documento, Long clienteActualId) {
        clienteRepository.findByTipoDocumentoAndNumeroDocumento(tipo, documento)
                .filter(cliente -> !cliente.getId().equals(clienteActualId))
                .ifPresent(cliente -> {
                    throw new BusinessException(
                            "Ya existe un cliente con documento " + tipo + " " + documento);
                });
    }

    private String validarYNormalizarDocumento(TipoDocumento tipo, String numeroDocumento) {
        String documento = normalizarDocumento(tipo, numeroDocumento);
        if (tipo == TipoDocumento.DNI && !documento.matches("\\d{8}")) {
            throw new BusinessException("El DNI debe tener 8 digitos");
        }
        if (tipo == TipoDocumento.RUC && !documento.matches("\\d{11}")) {
            throw new BusinessException("El RUC debe tener 11 digitos");
        }
        return documento;
    }

    private String normalizarDocumento(TipoDocumento tipo, String numeroDocumento) {
        if (tipo == TipoDocumento.CONSUMIDOR_FINAL) {
            return "CF";
        }
        if (!StringUtils.hasText(numeroDocumento)) {
            throw new BusinessException("El numeroDocumento es obligatorio");
        }
        return numeroDocumento.trim();
    }

    private ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getTipoDocumento(),
                cliente.getNumeroDocumento(),
                cliente.getNombres(),
                cliente.getApellidos(),
                cliente.getRazonSocial(),
                cliente.getCorreo(),
                cliente.getTelefono(),
                cliente.getDireccion(),
                cliente.getActivo(),
                cliente.getNombreComercial(),
                cliente.getCorreo(),
                cliente.getUsuarioId(),
                cliente.getCreatedAt(),
                cliente.getUpdatedAt()
        );
    }

    private AuditoriaEventoRequest evento(
            String accion,
            String entidad,
            String entidadId,
            Long usuarioId,
            String username,
            String roles,
            Long clienteId,
            String resultado,
            String detalleJson,
            String errorMensaje
    ) {
        return new AuditoriaEventoRequest(
                "auth-service",
                accion,
                entidad,
                entidadId,
                usuarioId,
                username,
                roles,
                null,
                null,
                clienteId,
                null,
                null,
                null,
                null,
                null,
                resultado,
                detalleJson,
                errorMensaje
        );
    }
}
