ALTER TABLE solicitudes_delivery ADD COLUMN fecha_entrega DATETIME NULL;
CREATE INDEX idx_delivery_repartidor_estado ON solicitudes_delivery (repartidor_id, estado);
