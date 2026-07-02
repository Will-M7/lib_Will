CREATE TABLE tiendas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(40) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    direccion VARCHAR(300),
    ubigeo VARCHAR(12),
    departamento VARCHAR(80),
    provincia VARCHAR(80),
    distrito VARCHAR(80),
    latitud DECIMAL(10, 7),
    longitud DECIMAL(10, 7),
    telefono VARCHAR(30),
    correo VARCHAR(180),
    estado VARCHAR(30) NOT NULL,
    atiende_online BOOLEAN NOT NULL DEFAULT TRUE,
    permite_venta_offline BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tiendas_codigo UNIQUE (codigo)
);

CREATE TABLE terminales_pos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tienda_id BIGINT NOT NULL,
    codigo VARCHAR(60) NOT NULL,
    nombre VARCHAR(120),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    ultimo_sync DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_terminales_tienda_codigo UNIQUE (tienda_id, codigo),
    CONSTRAINT fk_terminales_tienda FOREIGN KEY (tienda_id) REFERENCES tiendas(id)
);

CREATE TABLE zonas_cobertura (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tienda_id BIGINT NOT NULL,
    departamento VARCHAR(80) NOT NULL,
    provincia VARCHAR(80) NOT NULL,
    distrito VARCHAR(80) NOT NULL,
    costo_envio DECIMAL(12, 2) NOT NULL,
    tiempo_estimado_min INT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uk_zonas_tienda_ubicacion UNIQUE (tienda_id, departamento, provincia, distrito),
    CONSTRAINT fk_zonas_tienda FOREIGN KEY (tienda_id) REFERENCES tiendas(id)
);
