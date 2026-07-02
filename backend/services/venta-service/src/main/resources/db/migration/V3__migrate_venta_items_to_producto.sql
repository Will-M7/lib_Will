ALTER TABLE venta_items
    RENAME COLUMN libro_id TO producto_id,
    RENAME COLUMN titulo_libro_snapshot TO nombre_producto_snapshot;
