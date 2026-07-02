CREATE TABLE eventos_auditoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    fecha_hora DATETIME(6) NOT NULL,
    servicio_origen VARCHAR(80) NOT NULL,
    accion VARCHAR(100) NOT NULL,
    entidad VARCHAR(100) NOT NULL,
    entidad_id VARCHAR(120),
    usuario_id BIGINT,
    username VARCHAR(120),
    roles VARCHAR(500),
    tienda_id BIGINT,
    terminal_id BIGINT,
    cliente_id BIGINT,
    operacion_id VARCHAR(80),
    canal VARCHAR(40),
    ip VARCHAR(80),
    estado_anterior VARCHAR(120),
    estado_nuevo VARCHAR(120),
    resultado VARCHAR(20) NOT NULL,
    detalle_json VARCHAR(4000),
    error_mensaje VARCHAR(500),
    PRIMARY KEY (id)
);

CREATE INDEX idx_auditoria_fecha ON eventos_auditoria (fecha_hora);
CREATE INDEX idx_auditoria_usuario ON eventos_auditoria (usuario_id);
CREATE INDEX idx_auditoria_tienda ON eventos_auditoria (tienda_id);
CREATE INDEX idx_auditoria_cliente ON eventos_auditoria (cliente_id);
CREATE INDEX idx_auditoria_entidad ON eventos_auditoria (entidad, entidad_id);
CREATE INDEX idx_auditoria_accion ON eventos_auditoria (accion);
CREATE INDEX idx_auditoria_servicio ON eventos_auditoria (servicio_origen);
CREATE INDEX idx_auditoria_operacion ON eventos_auditoria (operacion_id);
