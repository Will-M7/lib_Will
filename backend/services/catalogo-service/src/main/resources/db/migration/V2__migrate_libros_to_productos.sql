CREATE TABLE productos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(180) NOT NULL,
    descripcion VARCHAR(1000) NULL,
    sku VARCHAR(60) NOT NULL,
    codigo_barras VARCHAR(60) NULL,
    presentacion VARCHAR(100) NULL,
    categoria_id BIGINT NOT NULL,
    precio_minorista DECIMAL(12,2) NOT NULL,
    precio_mayorista DECIMAL(12,2) NULL,
    precio_costo DECIMAL(12,2) NOT NULL,
    precio_sin_igv DECIMAL(12,2) NULL,
    precio_mayorista_sin_igv DECIMAL(12,2) NULL,
    unidad_medida_sunat VARCHAR(10) NOT NULL,
    tipo_afectacion_igv VARCHAR(10) NOT NULL,
    imagen_url VARCHAR(500) NULL,
    tipo_producto VARCHAR(40) NOT NULL,
    autor VARCHAR(150) NULL,
    editorial VARCHAR(150) NULL,
    isbn VARCHAR(30) NULL,
    visible_web BOOLEAN NOT NULL DEFAULT TRUE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'flyway-v2',
    updated_by VARCHAR(100) NOT NULL DEFAULT 'flyway-v2',
    PRIMARY KEY (id),
    CONSTRAINT uk_productos_sku UNIQUE (sku),
    CONSTRAINT uk_productos_codigo_barras UNIQUE (codigo_barras),
    CONSTRAINT uk_productos_isbn UNIQUE (isbn),
    INDEX idx_productos_categoria (categoria_id),
    INDEX idx_productos_tipo_activo (tipo_producto, activo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO productos (
    id,
    nombre,
    descripcion,
    sku,
    categoria_id,
    precio_minorista,
    precio_mayorista,
    precio_costo,
    precio_sin_igv,
    precio_mayorista_sin_igv,
    unidad_medida_sunat,
    tipo_afectacion_igv,
    imagen_url,
    tipo_producto,
    autor,
    editorial,
    isbn,
    visible_web,
    activo,
    created_at,
    updated_at,
    created_by,
    updated_by
)
SELECT
    id,
    titulo,
    descripcion,
    CASE
        WHEN isbn IS NOT NULL AND TRIM(isbn) <> '' THEN UPPER(TRIM(isbn))
        ELSE CONCAT('LEGACY-', LPAD(id, 10, '0'))
    END,
    categoria_id,
    precio,
    precio_mayorista,
    precio,
    ROUND(precio / 1.18, 2),
    CASE
        WHEN precio_mayorista IS NULL THEN NULL
        ELSE ROUND(precio_mayorista / 1.18, 2)
    END,
    'NIU',
    '10',
    imagen_url,
    'LIBRO',
    autor,
    editorial,
    NULLIF(TRIM(isbn), ''),
    TRUE,
    activo,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'flyway-v2',
    'flyway-v2'
FROM libros;

DROP TABLE libros;
