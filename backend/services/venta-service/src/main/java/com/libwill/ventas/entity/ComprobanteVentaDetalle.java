package com.libwill.ventas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "comprobantes_venta_detalle")
public class ComprobanteVentaDetalle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comprobante_id", nullable = false)
    private ComprobanteVenta comprobante;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Column(length = 80)
    private String sku;
    @Column(name = "nombre_producto", nullable = false, length = 200)
    private String nombreProducto;
    @Column(nullable = false)
    private Integer cantidad;
    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal igv;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;
}
