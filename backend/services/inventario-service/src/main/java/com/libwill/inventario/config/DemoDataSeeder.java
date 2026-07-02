package com.libwill.inventario.config;

import com.libwill.inventario.entity.StockProducto;
import com.libwill.inventario.repository.StockProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
@RequiredArgsConstructor
public class DemoDataSeeder {

    private final StockProductoRepository stocks;

    @Bean
    CommandLineRunner inventarioDemoSeed() {
        return args -> {
            stock(101L, 1L, 30, 5);
            stock(102L, 1L, 40, 8);
            stock(103L, 1L, 15, 3);
            stock(101L, 2L, 8, 2);
        };
    }

    private void stock(Long productoId, Long tiendaId, Integer cantidad, Integer minimo) {
        stocks.findByProductoIdAndTiendaId(productoId, tiendaId)
                .orElseGet(() -> stocks.save(StockProducto.builder()
                        .productoId(productoId)
                        .tiendaId(tiendaId)
                        .cantidadDisponible(cantidad)
                        .cantidadReservada(0)
                        .stockMinimo(minimo)
                        .activo(true)
                        .build()));
    }
}
