package com.libwill.auditoria.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.libwill.auditoria.dto.*;
import com.libwill.auditoria.entity.ResultadoAuditoria;
import com.libwill.auditoria.repository.EventoAuditoriaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
class EventoAuditoriaServiceTest {
    @Autowired EventoAuditoriaService service;
    @Autowired EventoAuditoriaRepository repository;

    @Test
    void creaYFiltraEventos() {
        repository.deleteAll();
        var creado = service.crear(new EventoAuditoriaRequest(
                "venta-service", "VENTA_CREADA", "VENTA", "100", 1L, "admin",
                "ROLE_ADMIN", 1L, 1L, 42L, "op-1", "FISICA", "127.0.0.1",
                "REGISTRADA", "CONFIRMADA", ResultadoAuditoria.EXITOSO, "{\"total\":10}", null
        ));

        assertThat(creado.id()).isNotNull();
        assertThat(service.obtener(creado.id()).accion()).isEqualTo("VENTA_CREADA");
        var page = service.buscar(new EventoAuditoriaFiltro(null, null, "venta-service", null, "VENTA",
                null, null, 1L, null, "op-1", ResultadoAuditoria.EXITOSO), PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
    }
}
