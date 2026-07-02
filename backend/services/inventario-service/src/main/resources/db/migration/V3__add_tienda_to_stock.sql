ALTER TABLE stock_productos
    ADD COLUMN tienda_id BIGINT NOT NULL DEFAULT 1;

ALTER TABLE stock_productos
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE stock_productos
    ADD COLUMN created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6);

ALTER TABLE stock_productos
    ADD COLUMN updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6);

ALTER TABLE movimientos_inventario
    ADD COLUMN tienda_id BIGINT NOT NULL DEFAULT 1;

ALTER TABLE stock_productos
    DROP INDEX uk_stock_libros_libro;

ALTER TABLE stock_productos
    ADD CONSTRAINT uk_stock_productos_producto_tienda UNIQUE (producto_id, tienda_id);

CREATE INDEX idx_movimientos_producto_tienda_fecha
    ON movimientos_inventario (producto_id, tienda_id, fecha_movimiento);
