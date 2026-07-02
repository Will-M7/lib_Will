-- Requerido para permitir ventas rapidas sin cliente.
-- Ejecutar conectado a db_venta antes de iniciar venta-service con ddl-auto=validate.

ALTER TABLE ventas
    MODIFY COLUMN cliente_id BIGINT NULL;

