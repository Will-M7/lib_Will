-- Migracion opcional para MySQL cuando db_auth y db_cliente son accesibles
-- desde la misma instancia y el usuario tiene permisos sobre ambos esquemas.
-- Ejecutar despues de V2__create_clientes_table.sql.

INSERT INTO db_auth.clientes (
    id,
    tipo_documento,
    numero_documento,
    nombres,
    apellidos,
    razon_social,
    nombre_comercial,
    direccion,
    correo,
    telefono,
    activo,
    created_at,
    updated_at
)
SELECT
    origen.id,
    origen.tipo_documento,
    origen.numero_documento,
    origen.nombres,
    origen.apellidos,
    origen.razon_social,
    NULL,
    origen.direccion,
    origen.email,
    origen.telefono,
    origen.activo,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM db_cliente.clientes origen
WHERE NOT EXISTS (
    SELECT 1
    FROM db_auth.clientes destino
    WHERE destino.id = origen.id
);

-- El script es repetible por ID. Si existe el mismo documento con un ID distinto,
-- la restriccion uk_cliente_documento detiene la migracion para evitar asociar ventas
-- historicas con un cliente incorrecto.
