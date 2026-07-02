package com.libwill.ventas.controller;

import com.libwill.ventas.dto.OutboxEventResponse;
import com.libwill.ventas.dto.OutboxProcessResponse;
import com.libwill.ventas.service.OutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ventas/outbox")
public class OutboxController {
    private final OutboxService outboxService;

    @GetMapping
    public Page<OutboxEventResponse> listar(Pageable pageable) {
        return outboxService.listar(pageable);
    }

    @PostMapping("/procesar-pendientes")
    public OutboxProcessResponse procesarPendientes() {
        return outboxService.procesarPendientes();
    }
}
