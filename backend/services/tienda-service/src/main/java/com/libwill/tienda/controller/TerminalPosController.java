package com.libwill.tienda.controller;

import com.libwill.tienda.dto.TerminalPosRequest;
import com.libwill.tienda.dto.TerminalPosResponse;
import com.libwill.tienda.service.TerminalPosService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import com.libwill.tienda.service.TiendaScopeService;

@RestController
@RequestMapping("/api/tiendas/{tiendaId}/terminales")
@RequiredArgsConstructor
public class TerminalPosController {

    private final TerminalPosService terminalPosService;
    private final TiendaScopeService scope;

    @GetMapping
    public List<TerminalPosResponse> listar(@PathVariable Long tiendaId, Authentication authentication) {
        scope.validar(tiendaId, authentication);
        return terminalPosService.listar(tiendaId);
    }

    @GetMapping("/{terminalId}")
    public TerminalPosResponse obtener(@PathVariable Long tiendaId, @PathVariable Long terminalId, Authentication authentication) {
        scope.validar(tiendaId, authentication);
        return terminalPosService.obtener(tiendaId, terminalId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TerminalPosResponse crear(@PathVariable Long tiendaId, @Valid @RequestBody TerminalPosRequest request) {
        return terminalPosService.crear(tiendaId, request);
    }

    @PatchMapping("/{terminalId}/sync")
    public TerminalPosResponse registrarSync(@PathVariable Long tiendaId, @PathVariable Long terminalId) {
        return terminalPosService.registrarSync(tiendaId, terminalId);
    }
}
