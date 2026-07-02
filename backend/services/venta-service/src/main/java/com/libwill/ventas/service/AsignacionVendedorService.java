package com.libwill.ventas.service;

import com.libwill.ventas.client.AuthVendedoresClient;
import com.libwill.ventas.entity.AsignacionVendedorOnline;
import com.libwill.ventas.repository.AsignacionVendedorOnlineRepository;
import java.util.Comparator;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AsignacionVendedorService {
    private final AuthVendedoresClient auth;
    private final AsignacionVendedorOnlineRepository repo;
    @Value("${internal.api-key:libwill-internal-dev}") private String internalApiKey;

    @Transactional
    public Long siguiente(Long tiendaId) {
        var vendedores = auth.listar(tiendaId, internalApiKey).stream()
                .filter(v -> Boolean.TRUE.equals(v.activo()))
                .sorted(Comparator.comparing(v -> v.usuarioId())).toList();
        if (vendedores.isEmpty()) return null;
        var control = repo.findByTiendaIdForUpdate(tiendaId).orElseGet(() ->
                repo.saveAndFlush(AsignacionVendedorOnline.builder().tiendaId(tiendaId).version(0L).build()));
        int actual = -1;
        for (int i = 0; i < vendedores.size(); i++) {
            if (Objects.equals(vendedores.get(i).usuarioId(), control.getUltimoVendedorId())) actual = i;
        }
        Long siguiente = vendedores.get((actual + 1) % vendedores.size()).usuarioId();
        control.setUltimoVendedorId(siguiente);
        repo.save(control);
        return siguiente;
    }
}
