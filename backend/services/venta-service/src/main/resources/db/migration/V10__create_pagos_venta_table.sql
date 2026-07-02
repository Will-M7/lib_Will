CREATE TABLE pagos_venta (
    id BIGINT NOT NULL AUTO_INCREMENT,
    venta_id BIGINT NOT NULL,
    cliente_id BIGINT NOT NULL,
    tienda_id BIGINT NOT NULL,
    metodo_pago VARCHAR(30) NOT NULL,
    estado_pago VARCHAR(30) NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    moneda VARCHAR(3) NOT NULL,
    referencia_operacion VARCHAR(120),
    observacion_cliente VARCHAR(500),
    observacion_revision VARCHAR(500),
    comprobante_archivo_nombre VARCHAR(255),
    comprobante_archivo_path VARCHAR(500),
    comprobante_content_type VARCHAR(100),
    comprobante_tamano_bytes BIGINT,
    fecha_registro DATETIME(6) NOT NULL,
    fecha_subida_comprobante DATETIME(6),
    fecha_revision DATETIME(6),
    revisado_por_usuario_id BIGINT,
    revisado_por_username VARCHAR(120),
    operacion_id VARCHAR(36) NOT NULL,
    activo BOOLEAN NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_pagos_venta_venta_id ON pagos_venta (venta_id);
CREATE INDEX idx_pagos_venta_cliente_id ON pagos_venta (cliente_id);
CREATE INDEX idx_pagos_venta_tienda_id ON pagos_venta (tienda_id);
CREATE INDEX idx_pagos_venta_estado ON pagos_venta (estado_pago);
CREATE INDEX idx_pagos_venta_metodo ON pagos_venta (metodo_pago);
CREATE INDEX idx_pagos_venta_operacion ON pagos_venta (operacion_id);
CREATE INDEX idx_pagos_venta_fecha ON pagos_venta (fecha_registro);
CREATE UNIQUE INDEX uk_pagos_venta_operacion_id ON pagos_venta (operacion_id);
