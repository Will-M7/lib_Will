package com.libwill.tienda.controller;

import com.libwill.tienda.dto.ZonaCoberturaRequest;
import com.libwill.tienda.dto.ZonaCoberturaResponse;
import com.libwill.tienda.service.ZonaCoberturaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tiendas/{tiendaId}/zonas")
@RequiredArgsConstructor
public class ZonaCoberturaController {

    private final ZonaCoberturaService zonaCoberturaService;

    @GetMapping
    public List<ZonaCoberturaResponse> listar(@PathVariable Long tiendaId) {
        return zonaCoberturaService.listar(tiendaId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ZonaCoberturaResponse crear(@PathVariable Long tiendaId, @Valid @RequestBody ZonaCoberturaRequest request) {
        return zonaCoberturaService.crear(tiendaId, request);
    }

    @DeleteMapping("/{zonaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long tiendaId, @PathVariable Long zonaId) {
        zonaCoberturaService.eliminar(tiendaId, zonaId);
    }
}
