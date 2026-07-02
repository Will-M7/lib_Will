CREATE TABLE series_comprobante (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tipo_comprobante VARCHAR(20) NOT NULL,
    serie VARCHAR(10) NOT NULL,
    ultimo_numero BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_series_tipo_serie UNIQUE (tipo_comprobante, serie)
);

INSERT INTO series_comprobante (tipo_comprobante, serie, ultimo_numero) VALUES
('TICKET', 'T001', 0),
('BOLETA', 'B001', 0),
('FACTURA', 'F001', 0);

CREATE TABLE comprobantes_venta (
    id BIGINT NOT NULL AUTO_INCREMENT,
    venta_id BIGINT NOT NULL,
    cliente_id BIGINT,
    tienda_id BIGINT NOT NULL,
    terminal_id BIGINT,
    tipo_comprobante VARCHAR(20) NOT NULL,
    estado_comprobante VARCHAR(20) NOT NULL,
    serie VARCHAR(10) NOT NULL,
    numero VARCHAR(12) NOT NULL,
    correlativo BIGINT NOT NULL,
    moneda VARCHAR(3) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    igv DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    fecha_emision DATETIME(6) NOT NULL,
    fecha_anulacion DATETIME(6),
    motivo_anulacion VARCHAR(300),
    cliente_tipo_documento VARCHAR(30),
    cliente_numero_documento VARCHAR(20),
    cliente_nombre VARCHAR(200),
    cliente_direccion VARCHAR(300),
    ruc_empresa VARCHAR(11) NOT NULL,
    razon_social_empresa VARCHAR(200) NOT NULL,
    direccion_empresa VARCHAR(300) NOT NULL,
    hash_interno VARCHAR(64) NOT NULL,
    operacion_id VARCHAR(36) NOT NULL,
    activo BOOLEAN NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_comprobantes_serie_numero UNIQUE (serie, numero),
    CONSTRAINT uk_comprobantes_venta_activa UNIQUE (venta_id, activo)
);

CREATE TABLE comprobantes_venta_detalle (
    id BIGINT NOT NULL AUTO_INCREMENT,
    comprobante_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    sku VARCHAR(80),
    nombre_producto VARCHAR(200) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    igv DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_comprobantes_detalle_comprobante FOREIGN KEY (comprobante_id) REFERENCES comprobantes_venta (id)
);

CREATE INDEX idx_comprobantes_venta_venta_id ON comprobantes_venta (venta_id);
CREATE INDEX idx_comprobantes_venta_cliente_id ON comprobantes_venta (cliente_id);
CREATE INDEX idx_comprobantes_venta_tienda_id ON comprobantes_venta (tienda_id);
CREATE INDEX idx_comprobantes_venta_tipo ON comprobantes_venta (tipo_comprobante);
CREATE INDEX idx_comprobantes_venta_estado ON comprobantes_venta (estado_comprobante);
CREATE INDEX idx_comprobantes_venta_fecha ON comprobantes_venta (fecha_emision);
