package com.libwill.ventas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "venta_items")
public class VentaItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "venta_id", nullable = false)
    private Venta venta;
    @Column(nullable = false, length = 50)
    private String lineaId;
    @Column(nullable = false)
    private Long productoId;
    @Column(nullable = false, length = 180)
    private String nombreProductoSnapshot;
    @Column(nullable = false)
    private Integer cantidad;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
}
