DROP DATABASE IF EXISTS fem;
CREATE DATABASE fem
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE fem;

CREATE TABLE IF NOT EXISTS cargo (
    id_cargo  INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(50)   NOT NULL UNIQUE,
    salario   DECIMAL(12,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS empleado (
    id_empleado      INT AUTO_INCREMENT PRIMARY KEY,
    documento        VARCHAR(15)   NOT NULL UNIQUE,
    nombres          VARCHAR(60)   NOT NULL,
    apellidos        VARCHAR(60)   NOT NULL,
    celular          VARCHAR(15)   NOT NULL UNIQUE,
    correo           VARCHAR(80),
    direccion        VARCHAR(120),
    fecha_nacimiento DATE          NOT NULL,
    cargo_id         INT           NOT NULL,
    salario          DECIMAL(12,2) NOT NULL,
    activo           BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_emp_cargo FOREIGN KEY (cargo_id) REFERENCES cargo(id_cargo)
);

CREATE TABLE IF NOT EXISTS afiliacion (
    id_afiliacion    INT AUTO_INCREMENT PRIMARY KEY,
    id_empleado      INT           NOT NULL UNIQUE,
    fecha_afiliacion DATE          NOT NULL,
    aporte_mensual   DECIMAL(12,2) NOT NULL,
    saldo_ahorro     DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    activo           BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_afi_emp FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado)
);

CREATE TABLE IF NOT EXISTS aporte (
    id_aporte     INT AUTO_INCREMENT PRIMARY KEY,
    id_afiliacion INT           NOT NULL,
    periodo       VARCHAR(7)    NOT NULL,
    monto         DECIMAL(12,2) NOT NULL,
    fecha_aporte  DATE          NOT NULL,
    observacion   VARCHAR(150),
    CONSTRAINT fk_apo_afi FOREIGN KEY (id_afiliacion) REFERENCES afiliacion(id_afiliacion)
);

CREATE TABLE IF NOT EXISTS tipo_prestamo (
    id_tipo    INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(30)   NOT NULL UNIQUE,
    monto_max  DECIMAL(12,2) NOT NULL,
    plazo_max  INT           NOT NULL,
    tasa       DECIMAL(5,2)  NOT NULL
);

CREATE TABLE IF NOT EXISTS prestamo (
    id_prestamo      INT AUTO_INCREMENT PRIMARY KEY,
    id_empleado      INT           NOT NULL,
    id_tipo          INT           NOT NULL,
    monto            DECIMAL(12,2) NOT NULL,
    plazo_meses      INT           NOT NULL,
    tasa             DECIMAL(5,2)  NOT NULL,
    cuota_mensual    DECIMAL(12,2) NOT NULL,
    descuenta_nomina BOOLEAN       NOT NULL DEFAULT TRUE,
    estado           VARCHAR(15)   NOT NULL DEFAULT 'solicitado',
    fecha_solicitud  DATE          NOT NULL,
    CONSTRAINT fk_pre_emp  FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado),
    CONSTRAINT fk_pre_tipo FOREIGN KEY (id_tipo)     REFERENCES tipo_prestamo(id_tipo)
);

CREATE TABLE IF NOT EXISTS plan_pago (
    id_plan           INT AUTO_INCREMENT PRIMARY KEY,
    id_prestamo       INT           NOT NULL,
    numero_cuota      INT           NOT NULL,
    fecha_vencimiento DATE          NOT NULL,
    cuota             DECIMAL(12,2) NOT NULL,
    interes           DECIMAL(12,2) NOT NULL,
    abono_capital     DECIMAL(12,2) NOT NULL,
    saldo_restante    DECIMAL(12,2) NOT NULL,
    pagada            BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_plan_pre FOREIGN KEY (id_prestamo) REFERENCES prestamo(id_prestamo)
);

CREATE TABLE IF NOT EXISTS actualizacion_empleado (
    id_actualizacion INT AUTO_INCREMENT PRIMARY KEY,
    id_empleado      INT           NOT NULL,
    nombres_nuevo    VARCHAR(60)   NOT NULL,
    apellidos_nuevo  VARCHAR(60)   NOT NULL,
    celular_nuevo    VARCHAR(15)   NOT NULL,
    correo_nuevo     VARCHAR(80),
    direccion_nueva  VARCHAR(120),
    cargo_id_nuevo   INT           NOT NULL,
    salario_nuevo    DECIMAL(12,2) NOT NULL,
    estado           VARCHAR(15)   NOT NULL DEFAULT 'pendiente',
    creado_el        DATETIME      NOT NULL,
    aplicado_el      DATETIME      NULL,
    CONSTRAINT fk_act_emp   FOREIGN KEY (id_empleado)    REFERENCES empleado(id_empleado),
    CONSTRAINT fk_act_cargo FOREIGN KEY (cargo_id_nuevo) REFERENCES cargo(id_cargo)
);

CREATE TABLE IF NOT EXISTS firma (
    id_firma          INT AUTO_INCREMENT PRIMARY KEY,
    doc_tipo          VARCHAR(20) NOT NULL,
    referencia_id     INT         NOT NULL,
    firmante          VARCHAR(15) NOT NULL,
    codigo_otp        VARCHAR(6)  NOT NULL,
    intentos_fallidos INT         NOT NULL DEFAULT 0,
    enviado_el        DATETIME    NOT NULL,
    firmado_el        DATETIME    NULL,
    estado            VARCHAR(12) NOT NULL DEFAULT 'pendiente'
);

CREATE INDEX idx_firma_ref ON firma (doc_tipo, referencia_id, firmante);

CREATE TABLE IF NOT EXISTS descuento_nomina (
    id_descuento     INT AUTO_INCREMENT PRIMARY KEY,
    id_empleado      INT           NOT NULL,
    prestamo_id      INT           NULL,
    periodo          VARCHAR(7)    NOT NULL,
    tipo_descuento   VARCHAR(20)   NOT NULL,
    valor            DECIMAL(12,2) NOT NULL,
    fecha_generacion DATETIME      NOT NULL,
    CONSTRAINT fk_desc_emp FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado),
    CONSTRAINT fk_desc_pre FOREIGN KEY (prestamo_id) REFERENCES prestamo(id_prestamo)
);

INSERT INTO cargo (nombre, salario) VALUES
('Desarrollador Senior', 6800000.00),
('Analista de Datos',    5200000.00),
('Gerente General',      9500000.00),
('Ingeniero QA',         4600000.00),
('Diseñador UX/UI',      4800000.00),
('Administrador Cloud',  6200000.00);

INSERT INTO tipo_prestamo (nombre, monto_max, plazo_max, tasa) VALUES
('Vehiculo',  80000000.00, 60, 1.20),
('Libre',     20000000.00, 36, 1.80),
('Educativo', 15000000.00, 48, 0.90),
('Libranza',  10000000.00, 24, 1.50);

INSERT INTO empleado (documento, nombres, apellidos, celular, correo, direccion, fecha_nacimiento, cargo_id, salario, activo) VALUES
('1049650101', 'Santiago',  'Rojas Martínez',  '573102001001', 'santiago.rojas@fem.edu.co',   'Cra 10 # 22-15, Tunja',      '1998-04-14', 1, 6800000.00, TRUE),
('1049650102', 'Esmeralda', 'Gómez Vargas',    '573102001002', 'esmeralda.gomez@fem.edu.co',  'Cll 18 # 11-40, Duitama',    '1999-09-22', 2, 5200000.00, TRUE),
('1049650103', 'Carolina',  'Mendoza Duarte',  '573102001003', 'gerencia@fem.edu.co',         'Av Norte # 45-10, Tunja',    '1985-02-10', 3, 9500000.00, TRUE),
('1049650104', 'Andrés',    'Pérez Salamanca', '573102001004', 'andres.perez@fem.edu.co',     'Cra 7 # 14-08, Sogamoso',    '1994-11-03', 4, 4600000.00, TRUE),
('1049650105', 'Laura',     'Cárdenas Niño',   '573102001005', 'laura.cardenas@fem.edu.co',   'Cll 24 # 9-32, Tunja',       '1996-07-19', 5, 4800000.00, TRUE),
('1049650106', 'Mateo',     'Suárez Beltrán',  '573102001006', 'mateo.suarez@fem.edu.co',     'Cra 14 # 8-20, Paipa',       '1992-12-01', 6, 6200000.00, TRUE),
('1049650107', 'Valeria',   'Castillo López',  '573102001007', 'valeria.castillo@fem.edu.co', 'Cll 5 # 12-55, Villa Leyva', '1997-05-28', 4, 4600000.00, TRUE);

INSERT INTO afiliacion (id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro, activo) VALUES
(1, '2024-01-15', 300000.00, 3600000.00, TRUE),
(2, '2024-02-10', 250000.00, 2750000.00, TRUE),
(3, '2023-06-01', 500000.00, 9000000.00, TRUE),
(4, '2024-05-20', 200000.00, 1400000.00, TRUE),
(5, '2024-08-01', 220000.00, 1100000.00, TRUE),
(6, '2024-03-12', 280000.00, 2800000.00, TRUE);

INSERT INTO aporte (id_afiliacion, periodo, monto, fecha_aporte, observacion) VALUES
(1, '2026-11', 300000.00, '2026-11-30', 'Aporte mensual nómina noviembre'),
(2, '2026-11', 250000.00, '2026-11-30', 'Aporte mensual nómina noviembre'),
(3, '2026-11', 500000.00, '2026-11-30', 'Aporte mensual nómina noviembre');
