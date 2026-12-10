CREATE TABLE IF NOT EXISTS cargo (
    id_cargo INT AUTO_INCREMENT PRIMARY KEY,
    nombre   VARCHAR(50)   NOT NULL UNIQUE,
    salario  DECIMAL(12,2) NOT NULL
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
    saldo_ahorro     DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    activo           BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_afi_emp FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado)
);

CREATE TABLE IF NOT EXISTS aporte_ahorro (
    id_aporte     INT AUTO_INCREMENT PRIMARY KEY,
    id_afiliacion INT           NOT NULL,
    fecha_aporte  DATE          NOT NULL,
    monto         DECIMAL(12,2) NOT NULL,
    observacion   VARCHAR(150),
    CONSTRAINT fk_apo_afi FOREIGN KEY (id_afiliacion) REFERENCES afiliacion(id_afiliacion)
);

CREATE TABLE IF NOT EXISTS tipo_prestamo (
    id_tipo   INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(30)   NOT NULL UNIQUE,
    monto_max DECIMAL(12,2) NOT NULL,
    plazo_max INT           NOT NULL,
    tasa      DECIMAL(5,2)  NOT NULL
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

CREATE TABLE IF NOT EXISTS actualizacion_datos (
    id_actualizacion INT AUTO_INCREMENT PRIMARY KEY,
    id_empleado      INT           NOT NULL,
    nombres          VARCHAR(60)   NOT NULL,
    apellidos        VARCHAR(60)   NOT NULL,
    celular          VARCHAR(15)   NOT NULL,
    correo           VARCHAR(80),
    direccion        VARCHAR(120),
    fecha_nacimiento DATE          NOT NULL,
    cargo_id         INT           NOT NULL,
    salario          DECIMAL(12,2) NOT NULL,
    estado           VARCHAR(20)   NOT NULL DEFAULT 'pendiente_firma',
    fecha_solicitud  TIMESTAMP     NOT NULL,
    fecha_aplicacion TIMESTAMP     NULL,
    CONSTRAINT fk_act_emp   FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado),
    CONSTRAINT fk_act_cargo FOREIGN KEY (cargo_id)    REFERENCES cargo(id_cargo)
);

CREATE TABLE IF NOT EXISTS firma (
    id_firma          INT AUTO_INCREMENT PRIMARY KEY,
    doc_tipo          VARCHAR(20) NOT NULL,
    referencia_id     INT         NOT NULL,
    firmante          VARCHAR(15) NOT NULL,
    codigo_otp        VARCHAR(6)  NOT NULL,
    intentos_fallidos INT         NOT NULL DEFAULT 0,
    enviado_el        TIMESTAMP   NOT NULL,
    firmado_el        TIMESTAMP   NULL,
    estado            VARCHAR(12) NOT NULL DEFAULT 'pendiente'
);

CREATE TABLE IF NOT EXISTS descuento_nomina (
    id_descuento     INT AUTO_INCREMENT PRIMARY KEY,
    id_empleado      INT           NOT NULL,
    prestamo_id      INT           NULL,
    periodo          VARCHAR(7)    NOT NULL,
    tipo_descuento   VARCHAR(20)   NOT NULL,
    valor            DECIMAL(12,2) NOT NULL,
    fecha_generacion TIMESTAMP     NOT NULL,
    CONSTRAINT fk_desc_emp FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado),
    CONSTRAINT fk_desc_pre FOREIGN KEY (prestamo_id) REFERENCES prestamo(id_prestamo)
);
