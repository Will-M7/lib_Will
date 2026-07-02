package com.libwill.auth.repository;

import com.libwill.auth.entity.Cliente;
import com.libwill.auth.entity.TipoDocumento;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByTipoDocumentoAndNumeroDocumento(
            TipoDocumento tipoDocumento,
            String numeroDocumento
    );

    Optional<Cliente> findByUsuarioId(Long usuarioId);
}
