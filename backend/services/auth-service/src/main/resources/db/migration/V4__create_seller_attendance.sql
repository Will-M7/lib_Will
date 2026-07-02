CREATE TABLE asistencias_vendedores (
 id BIGINT NOT NULL AUTO_INCREMENT, usuario_id BIGINT NOT NULL, tienda_id BIGINT NOT NULL,
 fecha DATE NOT NULL, hora_entrada DATETIME NOT NULL, hora_salida DATETIME NULL,
 estado VARCHAR(30) NOT NULL, duracion_minutos BIGINT NULL,
 creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 actualizado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 PRIMARY KEY(id), INDEX idx_asistencia_usuario_estado(usuario_id,estado),
 INDEX idx_asistencia_tienda_fecha(tienda_id,fecha),
 CONSTRAINT fk_asistencia_usuario FOREIGN KEY(usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
