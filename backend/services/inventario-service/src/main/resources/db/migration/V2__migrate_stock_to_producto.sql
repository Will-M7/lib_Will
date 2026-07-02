ALTER TABLE stock_libros RENAME TO stock_productos;

ALTER TABLE stock_productos
    RENAME COLUMN libro_id TO producto_id;

ALTER TABLE movimientos_inventario
    RENAME COLUMN libro_id TO producto_id;
