ALTER TABLE ventas
    ADD COLUMN operacion_id VARCHAR(36) NULL;

UPDATE ventas
SET operacion_id = UUID()
WHERE operacion_id IS NULL;

ALTER TABLE ventas
    MODIFY operacion_id VARCHAR(36) NOT NULL;

CREATE UNIQUE INDEX uk_ventas_operacion_id
    ON ventas (operacion_id);
