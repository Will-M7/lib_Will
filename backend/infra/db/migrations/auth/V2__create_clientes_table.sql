-- Ejecutar conectado a db_auth antes de iniciar auth-service con ddl-auto=validate.

CREATE TABLE IF NOT EXISTS clientes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tipo_documento VARCHAR(30) NOT NULL,
    numero_documento VARCHAR(30) NULL,
    nombres VARCHAR(150) NULL,
    apellidos VARCHAR(150) NULL,
    razon_social VARCHAR(200) NULL,
    nombre_comercial VARCHAR(200) NULL,
    direccion VARCHAR(300) NULL,
    correo VARCHAR(180) NULL,
    telefono VARCHAR(30) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_cliente_documento UNIQUE (tipo_documento, numero_documento),
    INDEX idx_cliente_documento (tipo_documento, numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

