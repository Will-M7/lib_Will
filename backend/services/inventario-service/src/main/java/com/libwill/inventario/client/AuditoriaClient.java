package com.libwill.inventario.client;

import com.libwill.inventario.dto.AuditoriaEventoRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "auditoria-service", path = "/api/auditoria/eventos")
public interface AuditoriaClient {
    @PostMapping
    void registrar(@RequestBody AuditoriaEventoRequest request);
}
