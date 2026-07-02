package com.libwill.tienda.controller;

import com.libwill.tienda.dto.EstadoTiendaRequest;
import com.libwill.tienda.dto.OnlineRequest;
import com.libwill.tienda.dto.TiendaRequest;
import com.libwill.tienda.dto.TiendaResponse;
import com.libwill.tienda.service.TiendaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import com.libwill.tienda.service.TiendaScopeService;

@RestController
@RequestMapping("/api/tiendas")
@RequiredArgsConstructor
public class TiendaController {

    private final TiendaService tiendaService;
    private final TiendaScopeService scope;

    @GetMapping
    public List<TiendaResponse> listar(Authentication authentication) {
        return tiendaService.listar(authentication, scope);
    }

    @GetMapping("/{id}")
    public TiendaResponse obtener(@PathVariable Long id, Authentication authentication) {
        scope.validar(id, authentication);
        return tiendaService.obtener(id);
    }

    @GetMapping("/codigo/{codigo}")
    public TiendaResponse obtenerPorCodigo(@PathVariable String codigo) {
        return tiendaService.obtenerPorCodigo(codigo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TiendaResponse crear(@Valid @RequestBody TiendaRequest request) {
        return tiendaService.crear(request);
    }

    @PutMapping("/{id}")
    public TiendaResponse actualizar(@PathVariable Long id, @Valid @RequestBody TiendaRequest request) {
        return tiendaService.actualizar(id, request);
    }

    @PatchMapping("/{id}/estado")
    public TiendaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoTiendaRequest request) {
        return tiendaService.cambiarEstado(id, request);
    }

    @PatchMapping("/{id}/online")
    public TiendaResponse marcarOnline(@PathVariable Long id, @RequestBody(required = false) OnlineRequest request) {
        return tiendaService.marcarOnline(id, request);
    }

    @PatchMapping("/{id}/offline")
    public TiendaResponse marcarOffline(@PathVariable Long id) {
        return tiendaService.marcarOffline(id);
    }
}
