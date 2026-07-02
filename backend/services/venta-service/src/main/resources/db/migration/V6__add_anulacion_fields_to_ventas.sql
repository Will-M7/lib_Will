ALTER TABLE ventas
    ADD COLUMN fecha_anulacion DATETIME(6) NULL;

ALTER TABLE ventas
    ADD COLUMN motivo_anulacion VARCHAR(300) NULL;
