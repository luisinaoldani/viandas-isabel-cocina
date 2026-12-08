-- Ejecutar con la aplicacion detenida. No elimina tablas ni pedidos.
-- Para detalles antiguos se toma el precio actual: no hay historial recuperable.
USE viandas;
SET @safe_anterior = @@SESSION.SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;
SET @agregar_precio = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'detalle_pedido'
              AND column_name = 'precioUnitario'),
    'SELECT 1',
    'ALTER TABLE detalle_pedido ADD COLUMN precioUnitario DOUBLE UNSIGNED NULL');
PREPARE migracion_precio FROM @agregar_precio;
EXECUTE migracion_precio;
DEALLOCATE PREPARE migracion_precio;
UPDATE detalle_pedido dp
JOIN vianda v ON v.idVianda = dp.idVianda
SET dp.precioUnitario = v.precioUnitario
WHERE dp.precioUnitario IS NULL;
ALTER TABLE detalle_pedido MODIFY COLUMN precioUnitario DOUBLE UNSIGNED NOT NULL;
SET SQL_SAFE_UPDATES = @safe_anterior;
SELECT numero, idVianda, cantidad, precioUnitario FROM detalle_pedido;
