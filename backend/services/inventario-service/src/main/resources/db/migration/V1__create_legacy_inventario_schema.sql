CREATE TABLE stock_libros (
    id BIGINT NOT NULL AUTO_INCREMENT,
    activo BOOLEAN NOT NULL,
    cantidad_disponible INT NOT NULL,
    cantidad_reservada INT NOT NULL,
    libro_id BIGINT NOT NULL,
    stock_minimo INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_stock_libros_libro UNIQUE (libro_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movimientos_inventario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cantidad INT NOT NULL,
    fecha_movimiento DATETIME(6) NOT NULL,
    libro_id BIGINT NOT NULL,
    motivo VARCHAR(300) NULL,
    referencia VARCHAR(100) NULL,
    stock_anterior INT NOT NULL,
    stock_nuevo INT NOT NULL,
    tipo_movimiento ENUM(
        'AJUSTE',
        'INGRESO',
        'LIBERACION_RESERVA',
        'RESERVA',
        'SALIDA'
    ) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
