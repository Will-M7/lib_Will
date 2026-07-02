ALTER TABLE movimientos_inventario
    ADD COLUMN operacion_id VARCHAR(36) NULL;

CREATE INDEX idx_movimientos_operacion_id
    ON movimientos_inventario (operacion_id);

CREATE UNIQUE INDEX uk_movimientos_operacion_producto_tienda_tipo
    ON movimientos_inventario (operacion_id, producto_id, tienda_id, tipo_movimiento);
