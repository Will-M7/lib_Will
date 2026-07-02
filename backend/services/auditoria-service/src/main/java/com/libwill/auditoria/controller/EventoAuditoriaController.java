package com.libwill.auditoria.controller;

import com.libwill.auditoria.dto.*;
import com.libwill.auditoria.service.EventoAuditoriaService;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auditoria/eventos")
public class EventoAuditoriaController {
    private final EventoAuditoriaService service;

    @PostMapping
    public ResponseEntity<EventoAuditoriaResponse> crear(@Valid @RequestBody EventoAuditoriaRequest request) {
        EventoAuditoriaResponse response = service.crear(request);
        return ResponseEntity.created(URI.create("/api/auditoria/eventos/" + response.id())).body(response);
    }

    @GetMapping
    public Page<EventoAuditoriaResponse> buscar(
            EventoAuditoriaFiltro filtro,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "fechaHora"));
        return service.buscar(filtro, pageable);
    }

    @GetMapping("/{id}")
    public EventoAuditoriaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }
}
