USE fem;

SELECT
    e.id_empleado,
    e.documento,
    CONCAT(e.nombres, ' ', e.apellidos) AS empleado,
    e.salario,
    COALESCE(a.aporte_mensual, 0) AS aporte_mensual,
    COALESCE(SUM(CASE WHEN p.estado IN ('aprobado', 'en_pago') THEN p.cuota_mensual ELSE 0 END), 0) AS total_cuotas_prestamos,
    ROUND(
        (COALESCE(a.aporte_mensual, 0) + COALESCE(SUM(CASE WHEN p.estado IN ('aprobado', 'en_pago') THEN p.cuota_mensual ELSE 0 END), 0))
        / e.salario * 100, 2
    ) AS porcentaje_comprometido_salario
FROM empleado e
LEFT JOIN afiliacion a ON a.id_empleado = e.id_empleado AND a.activo = TRUE
LEFT JOIN prestamo p ON p.id_empleado = e.id_empleado
WHERE e.activo = TRUE
GROUP BY e.id_empleado, e.documento, e.nombres, e.apellidos, e.salario, a.aporte_mensual
ORDER BY porcentaje_comprometido_salario DESC;

SELECT
    d.periodo,
    e.documento,
    CONCAT(e.nombres, ' ', e.apellidos) AS empleado,
    SUM(CASE WHEN d.tipo_descuento = 'aporte_fondo' THEN d.valor ELSE 0 END) AS total_aporte,
    SUM(CASE WHEN d.tipo_descuento = 'cuota_prestamo' THEN d.valor ELSE 0 END) AS total_cuotas,
    SUM(d.valor) AS total_descuento_periodo
FROM descuento_nomina d
INNER JOIN empleado e ON e.id_empleado = d.id_empleado
WHERE d.periodo = '2026-12'
GROUP BY d.periodo, e.id_empleado, e.documento, e.nombres, e.apellidos
ORDER BY e.apellidos, e.nombres;

SELECT
    p.id_prestamo,
    CONCAT(e.nombres, ' ', e.apellidos) AS empleado,
    tp.nombre AS tipo_prestamo,
    p.monto,
    p.cuota_mensual,
    p.estado,
    MAX(CASE WHEN f.firmante = 'empleado' THEN f.estado ELSE 'sin_enviar' END) AS firma_empleado,
    MAX(CASE WHEN f.firmante = 'gerente'  THEN f.estado ELSE 'sin_enviar' END) AS firma_gerente
FROM prestamo p
INNER JOIN empleado e ON e.id_empleado = p.id_empleado
INNER JOIN tipo_prestamo tp ON tp.id_tipo = p.id_tipo
LEFT JOIN firma f ON f.doc_tipo = 'prestamo' AND f.referencia_id = p.id_prestamo
GROUP BY p.id_prestamo, e.nombres, e.apellidos, tp.nombre, p.monto, p.cuota_mensual, p.estado
ORDER BY p.id_prestamo DESC;

SELECT
    tp.nombre AS tipo_prestamo,
    COUNT(DISTINCT p.id_prestamo) AS cantidad_prestamos,
    COALESCE(SUM(d.valor), 0) AS total_recaudado_nomina
FROM tipo_prestamo tp
LEFT JOIN prestamo p ON p.id_tipo = tp.id_tipo
LEFT JOIN descuento_nomina d ON d.prestamo_id = p.id_prestamo AND d.tipo_descuento = 'cuota_prestamo'
GROUP BY tp.id_tipo, tp.nombre
ORDER BY total_recaudado_nomina DESC;
