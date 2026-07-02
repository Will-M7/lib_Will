package com.libwill.auth.client;

import com.libwill.auth.config.FeignAuthPropagationConfig;
import com.libwill.auth.dto.AuditoriaEventoRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "auditoria-service",
        path = "/api/auditoria/eventos",
        configuration = FeignAuthPropagationConfig.class
)
public interface AuditoriaClient {
    @PostMapping
    void registrar(@RequestBody AuditoriaEventoRequest request);
}
