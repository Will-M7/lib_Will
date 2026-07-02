package com.libwill.auth.service;

import com.libwill.auth.repository.ClienteRepository;
import com.libwill.auth.repository.UsuarioTiendaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioScopeService {

    private final ClienteRepository clientes;
    private final UsuarioTiendaRepository usuariosTiendas;

    @Transactional(readOnly = true)
    public Long clienteId(Long usuarioId) {
        return clientes.findByUsuarioId(usuarioId)
                .map(cliente -> cliente.getId())
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Long> tiendaIds(Long usuarioId) {
        return usuariosTiendas.findByUsuarioIdAndActivoTrueOrderByTiendaIdAsc(usuarioId)
                .stream()
                .map(usuarioTienda -> usuarioTienda.getTiendaId())
                .toList();
    }
}
