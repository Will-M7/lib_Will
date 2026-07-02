package com.libwill.catalogo.service;

import com.libwill.catalogo.dto.AuditoriaEventoRequest;
import com.libwill.catalogo.dto.CategoriaRequest;
import com.libwill.catalogo.dto.CategoriaResponse;
import com.libwill.catalogo.entity.Categoria;
import com.libwill.catalogo.exception.ResourceNotFoundException;
import com.libwill.catalogo.repository.CategoriaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final AuditoriaClientService auditoria;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtenerPorId(Long id) {
        return toResponse(buscarEntidad(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        Categoria categoria = Categoria.builder()
                .nombre(request.nombre())
                .descripcion(request.descripcion())
                .activo(request.activo() == null ? Boolean.TRUE : request.activo())
                .build();
        CategoriaResponse response = toResponse(categoriaRepository.save(categoria));
        auditar("CATEGORIA_CREADA", response, null);
        return response;
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarEntidad(id);
        categoria.setNombre(request.nombre());
        categoria.setDescripcion(request.descripcion());
        categoria.setActivo(request.activo() == null ? categoria.getActivo() : request.activo());
        CategoriaResponse response = toResponse(categoriaRepository.save(categoria));
        auditar("CATEGORIA_ACTUALIZADA", response, null);
        return response;
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarEntidad(id);
        categoriaRepository.delete(categoria);
    }

    @Transactional(readOnly = true)
    public Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada con id " + id));
    }

    private CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion(),
                categoria.getActivo()
        );
    }

    private void auditar(String accion, CategoriaResponse categoria, String errorMensaje) {
        auditoria.registrar(new AuditoriaEventoRequest(
                "catalogo-service",
                accion,
                "Categoria",
                String.valueOf(categoria.id()),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "activo=" + categoria.activo(),
                errorMensaje == null ? "EXITOSO" : "FALLIDO",
                "{\"nombre\":\"" + categoria.nombre() + "\"}",
                errorMensaje
        ));
    }
}
