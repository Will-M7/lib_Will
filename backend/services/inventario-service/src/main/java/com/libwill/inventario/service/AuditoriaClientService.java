package com.libwill.inventario.service;

import com.libwill.inventario.client.AuditoriaClient;
import com.libwill.inventario.dto.AuditoriaEventoRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditoriaClientService {
    private final AuditoriaClient auditoriaClient;

    public void registrar(AuditoriaEventoRequest request) {
        try {
            auditoriaClient.registrar(request);
        } catch (RuntimeException ex) {
            log.warn("No se pudo registrar auditoria {} {} {}: {}",
                    request.servicioOrigen(), request.accion(), request.entidadId(), ex.getMessage());
        }
    }
}
