ALTER TABLE venta_items
    ADD COLUMN linea_id VARCHAR(50) NULL;

UPDATE venta_items
SET linea_id = CONCAT('LEGACY-', id)
WHERE linea_id IS NULL;

ALTER TABLE venta_items
    MODIFY linea_id VARCHAR(50) NOT NULL;

CREATE INDEX idx_venta_items_venta_linea
    ON venta_items (venta_id, linea_id);
