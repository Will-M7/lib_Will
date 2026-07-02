ALTER TABLE movimientos_inventario
    ADD COLUMN linea_id VARCHAR(50) NULL;

UPDATE movimientos_inventario
SET linea_id = 'LEGACY'
WHERE linea_id IS NULL;

ALTER TABLE movimientos_inventario
    MODIFY linea_id VARCHAR(50) NOT NULL;

DROP INDEX uk_movimientos_operacion_producto_tienda_tipo
    ON movimientos_inventario;

CREATE UNIQUE INDEX uk_movimientos_operacion_linea_producto_tienda_tipo
    ON movimientos_inventario (operacion_id, linea_id, producto_id, tienda_id, tipo_movimiento);
