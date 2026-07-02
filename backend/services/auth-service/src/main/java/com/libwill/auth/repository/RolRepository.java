package com.libwill.auth.repository;

import com.libwill.auth.entity.Rol;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Long> { Optional<Rol> findByNombre(String nombre); }
