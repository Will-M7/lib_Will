ALTER TABLE stock_productos ADD COLUMN activo_en_tienda BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE stock_productos ADD COLUMN visible_en_tienda BOOLEAN NOT NULL DEFAULT TRUE;

CREATE INDEX idx_stock_productos_tienda_visible
    ON stock_productos (tienda_id, activo_en_tienda, visible_en_tienda);
