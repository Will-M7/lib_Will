package com.libwill.tienda.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tiendas")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tienda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 300)
    private String direccion;

    @Column(length = 12)
    private String ubigeo;

    @Column(length = 80)
    private String departamento;

    @Column(length = 80)
    private String provincia;

    @Column(length = 80)
    private String distrito;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitud;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitud;

    @Column(length = 30)
    private String telefono;

    @Column(length = 180)
    private String correo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoTienda estado;

    @Column(nullable = false)
    private Boolean atiendeOnline;

    @Column(nullable = false)
    private Boolean permiteVentaOffline;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (estado == null) {
            estado = EstadoTienda.ACTIVA;
        }
        if (atiendeOnline == null) {
            atiendeOnline = true;
        }
        if (permiteVentaOffline == null) {
            permiteVentaOffline = false;
        }
        if (estado == EstadoTienda.OFFLINE) {
            atiendeOnline = false;
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
        if (estado == EstadoTienda.OFFLINE) {
            atiendeOnline = false;
        }
    }
}
