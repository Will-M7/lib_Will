ALTER TABLE ventas
    ADD COLUMN tienda_id BIGINT NOT NULL DEFAULT 1;

ALTER TABLE ventas
    ADD COLUMN terminal_id BIGINT NULL;

CREATE INDEX idx_ventas_tienda_fecha
    ON ventas (tienda_id, fecha_venta);
