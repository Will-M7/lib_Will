CREATE TABLE categorias (
    id BIGINT NOT NULL AUTO_INCREMENT,
    activo BOOLEAN NOT NULL,
    descripcion VARCHAR(500) NULL,
    nombre VARCHAR(120) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE libros (
    id BIGINT NOT NULL AUTO_INCREMENT,
    activo BOOLEAN NOT NULL,
    autor VARCHAR(150) NOT NULL,
    categoria_id BIGINT NOT NULL,
    descripcion VARCHAR(1000) NULL,
    editorial VARCHAR(150) NULL,
    imagen_url VARCHAR(500) NULL,
    isbn VARCHAR(30) NULL,
    precio DECIMAL(10,2) NOT NULL,
    precio_mayorista DECIMAL(10,2) NULL,
    titulo VARCHAR(180) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_libros_isbn UNIQUE (isbn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
