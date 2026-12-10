INSERT INTO cargo (nombre, salario) VALUES
('Desarrollador Junior', 3200000.00),
('Desarrollador Senior', 6500000.00),
('Analista de Datos', 4800000.00),
('Arquitecto de Software', 9000000.00),
('Gerente del Fondo', 8500000.00),
('Auxiliar Administrativo', 2500000.00);

INSERT INTO tipo_prestamo (nombre, monto_max, plazo_max, tasa) VALUES
('Vehiculo',  80000000.00, 60, 1.20),
('Libre',     20000000.00, 36, 1.80),
('Educativo', 15000000.00, 48, 0.90),
('Libranza',  10000000.00, 24, 1.50);

INSERT INTO empleado (documento, nombres, apellidos, celular, correo, direccion, fecha_nacimiento, cargo_id, salario, activo) VALUES
('1049654321', 'Santiago', 'Rodríguez Pérez', '573101234567', 'santiago.rodriguez@fem.edu.co', 'Cra 12 # 15-30, Tunja', '1998-05-14', 2, 6500000.00, TRUE),
('1049654322', 'Esmeralda', 'Gómez Vargas', '573112345678', 'esmeralda.gomez@fem.edu.co', 'Cll 20 # 8-45, Duitama', '1999-08-22', 3, 4800000.00, TRUE),
('1049654323', 'Carlos Andrés', 'Martínez López', '573123456789', 'carlos.martinez@fem.edu.co', 'Av. Norte # 40-10, Tunja', '1992-03-10', 4, 9000000.00, TRUE),
('1049654324', 'Laura Sofía', 'Hernández Ruiz', '573134567890', 'laura.hernandez@fem.edu.co', 'Cll 18 # 11-22, Sogamoso', '1995-11-03', 1, 3200000.00, TRUE),
('1049654325', 'Mateo', 'Torres Díaz', '573145678901', 'mateo.torres@fem.edu.co', 'Cra 9 # 24-15, Tunja', '1990-07-19', 6, 2500000.00, TRUE),
('1049654326', 'Patricia', 'Mendoza Silva', '573156789012', 'patricia.mendoza@fem.edu.co', 'Cll 32 # 14-05, Tunja', '1985-01-28', 5, 8500000.00, TRUE);

INSERT INTO afiliacion (id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro, activo) VALUES
(1, '2025-01-15', 300000.00, 3600000.00, TRUE),
(2, '2025-02-01', 250000.00, 2750000.00, TRUE),
(3, '2024-06-10', 450000.00, 8100000.00, TRUE),
(4, '2025-05-20', 150000.00, 1200000.00, TRUE);

INSERT INTO aporte_ahorro (id_afiliacion, fecha_aporte, monto, observacion) VALUES
(1, '2026-11-01', 300000.00, 'Aporte mensual noviembre'),
(2, '2026-11-01', 250000.00, 'Aporte mensual noviembre'),
(3, '2026-11-01', 450000.00, 'Aporte mensual noviembre'),
(4, '2026-11-01', 150000.00, 'Aporte mensual noviembre');
