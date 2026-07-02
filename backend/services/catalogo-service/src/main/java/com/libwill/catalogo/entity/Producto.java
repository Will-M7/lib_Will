package com.libwill.catalogo.entity;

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

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    @Column(nullable = false, unique = true, length = 60)
    private String sku;

    @Column(unique = true, length = 60)
    private String codigoBarras;

    @Column(length = 100)
    private String presentacion;

    @Column(nullable = false)
    private Long categoriaId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioMinorista;

    @Column(precision = 12, scale = 2)
    private BigDecimal precioMayorista;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioCosto;

    @Column(precision = 12, scale = 2)
    private BigDecimal precioSinIgv;

    @Column(precision = 12, scale = 2)
    private BigDecimal precioMayoristaSinIgv;

    @Column(nullable = false, length = 10)
    private String unidadMedidaSunat;

    @Column(nullable = false, length = 10)
    private String tipoAfectacionIgv;

    @Column(length = 500)
    private String imagenUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TipoProducto tipoProducto;

    @Column(length = 150)
    private String autor;

    @Column(length = 150)
    private String editorial;

    @Column(unique = true, length = 30)
    private String isbn;

    @Column(nullable = false)
    private Boolean visibleWeb;

    @Column(nullable = false)
    private Boolean activo;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false, updatable = false, length = 100)
    private String createdBy;

    @Column(nullable = false, length = 100)
    private String updatedBy;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = createdAt == null ? now : createdAt;
        updatedAt = updatedAt == null ? now : updatedAt;
        createdBy = normalizarAuditoria(createdBy);
        updatedBy = normalizarAuditoria(updatedBy);
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
        updatedBy = normalizarAuditoria(updatedBy);
    }

    private String normalizarAuditoria(String value) {
        return value == null || value.isBlank() ? "system" : value;
    }
}
