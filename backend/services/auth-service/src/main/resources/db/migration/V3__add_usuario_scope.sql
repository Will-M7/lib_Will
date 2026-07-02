ALTER TABLE clientes
    ADD COLUMN usuario_id BIGINT NULL;

ALTER TABLE clientes
    ADD CONSTRAINT uk_clientes_usuario UNIQUE (usuario_id);

ALTER TABLE clientes
    ADD CONSTRAINT fk_clientes_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id);

CREATE TABLE usuarios_tiendas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    tienda_id BIGINT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_tienda UNIQUE (usuario_id, tienda_id),
    CONSTRAINT fk_usuarios_tiendas_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    INDEX idx_usuario_tienda_usuario (usuario_id),
    INDEX idx_usuario_tienda_tienda (tienda_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
