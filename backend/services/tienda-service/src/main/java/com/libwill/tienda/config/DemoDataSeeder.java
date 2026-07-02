package com.libwill.tienda.config;

import com.libwill.tienda.entity.EstadoTienda;
import com.libwill.tienda.entity.Tienda;
import com.libwill.tienda.repository.TerminalPosRepository;
import com.libwill.tienda.repository.TiendaRepository;
import com.libwill.tienda.repository.ZonaCoberturaRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@Profile("dev")
@RequiredArgsConstructor
public class DemoDataSeeder {

    private final TiendaRepository tiendas;
    private final TerminalPosRepository terminales;
    private final ZonaCoberturaRepository zonas;
    private final JdbcTemplate jdbc;

    @Bean
    CommandLineRunner tiendaDemoSeed() {
        return args -> {
            Tienda central = tienda(1L, "TDA-CENTRAL", "Tienda Central", EstadoTienda.ACTIVA, true);
            Tienda norte = tienda(2L, "TDA-NORTE", "Tienda Norte", EstadoTienda.OFFLINE, false);
            terminal(1L, central.getId(), "POS-CAJA-01", "Caja Central 01");
            terminal(2L, norte.getId(), "POS-CAJA-02", "Caja Norte 02");
            zona(1L, central.getId(), "Lima", "Lima", "Lima");
        };
    }

    private Tienda tienda(Long id, String codigo, String nombre, EstadoTienda estado, boolean atiendeOnline) {
        tiendas.findByCodigo(codigo).ifPresent(tienda -> {
            if (!id.equals(tienda.getId())) {
                throw new IllegalStateException("La tienda demo " + codigo
                        + " ya existe con ID distinto al esperado: " + tienda.getId());
            }
        });
        return tiendas.findById(id).map(tienda -> {
            if (!codigo.equals(tienda.getCodigo())) {
                throw new IllegalStateException("El ID demo de tienda " + id
                        + " ya existe con codigo distinto: " + tienda.getCodigo());
            }
            return tienda;
        }).orElseGet(() -> {
            jdbc.update("""
                    INSERT INTO tiendas (
                        id, codigo, nombre, direccion, ubigeo, departamento, provincia, distrito,
                        latitud, longitud, telefono, correo, estado, atiende_online,
                        permite_venta_offline, created_at, updated_at
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """,
                    id, codigo, nombre, "Av. Demo " + id, "150101", "Lima", "Lima", "Lima",
                    new BigDecimal("-12.0464000"), new BigDecimal("-77.0428000"), "01444000" + id,
                    codigo.toLowerCase() + "@libwill.com", estado.name(), atiendeOnline, true);
            return tiendas.findById(id).orElseThrow();
        });
    }

    private void terminal(Long id, Long tiendaId, String codigo, String nombre) {
        terminales.findById(id).ifPresent(terminal -> {
            if (!tiendaId.equals(terminal.getTiendaId()) || !codigo.equals(terminal.getCodigo())) {
                throw new IllegalStateException("El ID demo de terminal " + id
                        + " ya existe con tienda/codigo distinto");
            }
        });
        terminales.findByTiendaIdOrderByIdAsc(tiendaId).stream()
                .filter(terminal -> codigo.equals(terminal.getCodigo()))
                .findFirst()
                .ifPresent(terminal -> {
                    if (!id.equals(terminal.getId())) {
                        throw new IllegalStateException("La terminal demo " + codigo
                                + " ya existe con ID distinto al esperado: " + terminal.getId());
                    }
                });
        if (!terminales.existsById(id) && !terminales.existsByTiendaIdAndCodigo(tiendaId, codigo)) {
            jdbc.update("""
                    INSERT INTO terminales_pos (id, tienda_id, codigo, nombre, activo, created_at, updated_at)
                    VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """, id, tiendaId, codigo, nombre, true);
        }
    }

    private void zona(Long id, Long tiendaId, String departamento, String provincia, String distrito) {
        boolean existe = zonas.findByTiendaIdOrderByIdAsc(tiendaId).stream()
                .anyMatch(z -> departamento.equals(z.getDepartamento())
                        && provincia.equals(z.getProvincia())
                        && distrito.equals(z.getDistrito()));
        if (!existe) {
            jdbc.update("""
                    INSERT INTO zonas_cobertura (
                        id, tienda_id, departamento, provincia, distrito, costo_envio,
                        tiempo_estimado_min, activo
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, id, tiendaId, departamento, provincia, distrito, new BigDecimal("8.00"), 60, true);
        }
    }
}
