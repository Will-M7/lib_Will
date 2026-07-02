package com.libwill.delivery.config;

import com.libwill.delivery.entity.Repartidor;
import com.libwill.delivery.entity.TipoVehiculo;
import com.libwill.delivery.repository.RepartidorRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder {
  private static final Long REPARTIDOR_FRONT_USUARIO_ID = 10002L;

  private final RepartidorRepository repartidores;

  @Bean
  CommandLineRunner seedDelivery() {
    return args -> asegurarRepartidorFront();
  }

  private void asegurarRepartidorFront() {
    Repartidor repartidor = repartidores.findByUsuarioId(REPARTIDOR_FRONT_USUARIO_ID).orElseGet(() -> Repartidor.builder()
        .usuarioId(REPARTIDOR_FRONT_USUARIO_ID)
        .fechaAprobacion(LocalDateTime.now())
        .build());
    repartidor.setNombres("Repartidor");
    repartidor.setApellidos("Frontend");
    repartidor.setDocumento("76543212");
    repartidor.setTelefono("999888779");
    repartidor.setTipoVehiculo(TipoVehiculo.MOTO);
    repartidor.setPlaca("FRT-001");
    repartidor.setActivo(true);
    repartidor.setDisponible(false);
    if (repartidor.getFechaAprobacion() == null) {
      repartidor.setFechaAprobacion(LocalDateTime.now());
    }
    repartidores.save(repartidor);
  }
}
