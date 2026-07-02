ALTER TABLE ventas
 ADD COLUMN vendedor_id BIGINT NULL, ADD COLUMN vendedor_asignado_id BIGINT NULL,
 ADD COLUMN creado_por_usuario_id BIGINT NULL, ADD COLUMN tipo_cliente VARCHAR(20) NULL,
 ADD COLUMN cliente_invitado_nombre VARCHAR(180) NULL, ADD COLUMN cliente_invitado_documento VARCHAR(30) NULL,
 ADD COLUMN cliente_invitado_telefono VARCHAR(30) NULL, ADD COLUMN cliente_invitado_email VARCHAR(180) NULL,
 ADD COLUMN codigo_seguimiento VARCHAR(36) NULL, ADD COLUMN fecha_asignacion_vendedor DATETIME NULL;
CREATE UNIQUE INDEX uk_ventas_codigo_seguimiento ON ventas(codigo_seguimiento);
CREATE INDEX idx_ventas_vendedor ON ventas(vendedor_id);
CREATE INDEX idx_ventas_vendedor_asignado ON ventas(vendedor_asignado_id);
ALTER TABLE pagos_venta MODIFY cliente_id BIGINT NULL;
CREATE TABLE asignacion_vendedores_online(id BIGINT NOT NULL AUTO_INCREMENT,tienda_id BIGINT NOT NULL,ultimo_vendedor_id BIGINT NULL,version BIGINT NOT NULL DEFAULT 0,updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,PRIMARY KEY(id),UNIQUE KEY uk_asignacion_tienda(tienda_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
