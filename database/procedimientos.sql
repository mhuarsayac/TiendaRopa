-- ============================================================
--  NON CONFORMIST - 03 PROCEDIMIENTOS ALMACENADOS (v3)
--  Ejecutar DESPUÉS de creacion_tablas.sql e insertar_datos.sql
-- ============================================================
USE non_conformist;

DROP PROCEDURE IF EXISTS sp_consultar_bonos;
DROP PROCEDURE IF EXISTS sp_reporte_desempeno_productos;

DELIMITER $$

-- ============================================================
--  1. sp_consultar_bonos
--     Consulta cantidad de ventas, total vendido y bono (5%)
--     por vendedor en un año/mes (o todos si p_id_empleado es NULL).
-- ============================================================
CREATE PROCEDURE sp_consultar_bonos(
    IN p_id_empleado VARCHAR(10),
    IN p_anio INT,
    IN p_mes INT
)
BEGIN
    SELECT
        e.id_empleado,
        CONCAT(p.primer_nombre, ' ', COALESCE(CONCAT(p.segundo_nombre, ' '), ''), p.apellido_paterno) AS empleado,
        CAST(COUNT(v.id_venta) AS UNSIGNED) AS cantidad_ventas,
        CAST(COALESCE(SUM(v.total), 0.00) AS DECIMAL(10, 2)) AS total_ventas,
        CAST(
            CASE
                WHEN COALESCE(SUM(v.total), 0) >= 1500 THEN ROUND(COALESCE(SUM(v.total), 0) * 0.05 + e.bono, 2)
                WHEN COALESCE(SUM(v.total), 0) > 0     THEN ROUND(COALESCE(SUM(v.total), 0) * 0.05, 2)
                ELSE 0.00
            END
        AS DECIMAL(10, 2)) AS bono
    FROM empleado e
    INNER JOIN persona p ON e.id_persona = p.id_persona
    LEFT JOIN venta v ON v.id_empleado = e.id_empleado
        AND v.estado = 'REGISTRADA'
        AND YEAR(v.fecha_hora) = p_anio
        AND MONTH(v.fecha_hora) = p_mes
    WHERE (p_id_empleado IS NULL OR e.id_empleado = p_id_empleado)
    GROUP BY e.id_empleado, p.primer_nombre, p.segundo_nombre, p.apellido_paterno, e.bono
    ORDER BY total_ventas DESC;
END$$

-- ============================================================
--  2. sp_reporte_desempeno_productos
--     Reporte analítico de inventario, rotación, ingresos y
--     participación sobre las ventas totales usando:
--     - INNER JOIN y LEFT JOIN con tablas derivadas (subconsultas)
--     - Subconsulta escalar para calcular el % de participación
--     - COALESCE para manejo de valores nulos
--     - CAST para conversión explícita de tipos numéricos y texto
--     - CASE para clasificar el estado de stock y el rendimiento
-- ============================================================
CREATE PROCEDURE sp_reporte_desempeno_productos(
    IN p_id_categoria INT
)
BEGIN
    SELECT
        p.id_producto,
        p.codigo,
        p.nombre AS producto,
        c.nombre AS categoria,
        g.nombre AS genero,
        p.precio AS precio_lista,
        CAST(COALESCE(inv.total_variantes, 0) AS UNSIGNED) AS total_variantes,
        CAST(COALESCE(inv.stock_total, 0) AS SIGNED) AS stock_total,
        CAST(COALESCE(ven.unidades_vendidas, 0) AS UNSIGNED) AS unidades_vendidas,
        CAST(COALESCE(ven.ingresos_generados, 0.00) AS DECIMAL(10, 2)) AS ingresos_generados,
        CASE
            WHEN COALESCE(inv.stock_total, 0) = 0 THEN 'SIN_STOCK'
            WHEN COALESCE(inv.stock_total, 0) <= 15 THEN 'STOCK_CRITICO'
            WHEN COALESCE(inv.stock_total, 0) <= 35 THEN 'STOCK_NORMAL'
            ELSE 'SOBRESTOCK'
        END AS estado_inventario,
        CASE
            WHEN COALESCE(ven.ingresos_generados, 0) >= (
                SELECT COALESCE(AVG(sub.ingresos_prod), 0)
                FROM (
                    SELECT vp2.id_producto, SUM(dv2.subtotal) AS ingresos_prod
                    FROM detalle_venta dv2
                    INNER JOIN variante_producto vp2 ON dv2.id_variante = vp2.id_variante
                    INNER JOIN venta v2 ON dv2.id_venta = v2.id_venta
                    WHERE v2.estado = 'REGISTRADA'
                    GROUP BY vp2.id_producto
                ) AS sub
            ) AND COALESCE(ven.ingresos_generados, 0) > 0 THEN 'ALTO_RENDIMIENTO'
            WHEN COALESCE(ven.ingresos_generados, 0) > 0 THEN 'RENDIMIENTO_REGULAR'
            ELSE 'SIN_MOVIMIENTO'
        END AS clasificacion_ventas,
        CONCAT(
            CAST(
                ROUND(
                    COALESCE(ven.ingresos_generados, 0) * 100.0 /
                    COALESCE(NULLIF((SELECT SUM(v3.total) FROM venta v3 WHERE v3.estado = 'REGISTRADA'), 0), 1),
                    2
                ) AS CHAR(10)
            ),
            '%'
        ) AS participacion_ingresos
    FROM producto p
    INNER JOIN categoria c ON p.id_categoria = c.id_categoria
    INNER JOIN genero g ON p.id_genero = g.id_genero
    LEFT JOIN (
        SELECT
            vp.id_producto,
            COUNT(vp.id_variante) AS total_variantes,
            SUM(vp.stock) AS stock_total
        FROM variante_producto vp
        GROUP BY vp.id_producto
    ) AS inv ON p.id_producto = inv.id_producto
    LEFT JOIN (
        SELECT
            vp.id_producto,
            SUM(dv.cantidad) AS unidades_vendidas,
            SUM(dv.subtotal) AS ingresos_generados
        FROM detalle_venta dv
        INNER JOIN variante_producto vp ON dv.id_variante = vp.id_variante
        INNER JOIN venta v ON dv.id_venta = v.id_venta
        WHERE v.estado = 'REGISTRADA'
        GROUP BY vp.id_producto
    ) AS ven ON p.id_producto = ven.id_producto
    WHERE (p_id_categoria IS NULL OR p_id_categoria <= 0 OR p.id_categoria = p_id_categoria)
    ORDER BY ingresos_generados DESC, stock_total ASC;
END$$

DELIMITER ;
