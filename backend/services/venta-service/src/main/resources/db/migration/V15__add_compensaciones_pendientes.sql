CREATE TABLE compensaciones_pendientes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    venta_id BIGINT NOT NULL,
    operacion_id VARCHAR(100) NOT NULL,
    operacion_origen_id VARCHAR(100) NOT NULL,
    linea_id VARCHAR(50) NOT NULL,
    producto_id BIGINT NOT NULL,
    tienda_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    intentos INT NOT NULL,
    error_mensaje VARCHAR(500) NULL,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_ultimo_intento DATETIME(6) NULL,
    fecha_resolucion DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_compensaciones_operacion UNIQUE (operacion_id),
    INDEX idx_compensaciones_estado (estado),
    INDEX idx_compensaciones_venta (venta_id),
    CONSTRAINT fk_compensaciones_venta FOREIGN KEY (venta_id) REFERENCES ventas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE UNIQUE INDEX uk_comprobantes_operacion_id ON comprobantes_venta (operacion_id);
