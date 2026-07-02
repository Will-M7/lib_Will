package com.libwill.tienda.repository;

import com.libwill.tienda.entity.Tienda;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TiendaRepository extends JpaRepository<Tienda, Long> {

    Optional<Tienda> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);
}
