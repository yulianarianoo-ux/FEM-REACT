# Fondo de Empleados FEM — SENA CIMM (ADSO)

**Autores:** Santiago y Esmeralda  
**Tecnología:** Frontend React (Vite) + Backend Java 21 (Spring Boot + JDBC parametrizado + OpenPDF) + Base de datos MySQL 8.0

---

## 1. Descripción del Proyecto
Aplicación web para la gestión integral del **Fondo de Empleados FEM**:
- **Empleados y Cargos (RF-01..RF-04):** Registro, búsqueda por documento o apellido, edición con autorización OTP y borrado lógico.
- **Fondo y Ahorro (RF-05..RF-07):** Afiliación, registro de aportes mensuales con actualización de saldo y consulta de estado de cuenta.
- **Préstamos y Amortización (RF-08..RF-12):** Parametrización de líneas (Vehículo, Libre, Educativo, Libranza), cálculo de cuota fija (sistema francés), validación de capacidad de endeudamiento (50% del salario) y generación de tabla de amortización.
- **Firma Digital por WhatsApp OTP (RF-13..RF-20):** Flujo de código OTP de 6 dígitos (vigencia 10 minutos, máximo 3 intentos fallidos con reenvío automático) para actualización de datos del empleado y **doble firma (Empleado + Gerente)** en pagarés de préstamo.
- **Exportación a PDF (RF-24):** Generación de pagaré/contrato firmado con tabla de amortización y bloque de firmas digitales.
- **Descuentos por Nómina y Reportes (RF-21..RF-23):** Liquidación mensual de aportes y cuotas de préstamos aprobados, consolidado por empleado y reportes de cartera.

---

## 2. Arquitectura por Capas (Backend Java)
- `com.sena.fem.model`: Entidades del dominio (`Empleado`, `Cargo`, `Afiliacion`, `Aporte`, `TipoPrestamo`, `Prestamo`, `PlanPago`, `ActualizacionEmpleado`, `Firma`, `DescuentoNomina`).
- `com.sena.fem.repository`: Acceso a datos con `JdbcTemplate` y consultas **100% parametrizadas**.
- `com.sena.fem.service`: Reglas de negocio (`RN-01` a `RN-11`), amortización, OTP WhatsApp y generación de PDF.
- `com.sena.fem.controller`: API REST + manejo global de errores en español (`GlobalExceptionHandler`).

---

## 3. Requisitos e Instalación

### Requisitos
- Java 21 + Apache Maven 3.9+
- Node.js 18+ y npm
- MySQL Server 8.0

### Paso 1: Crear Base de Datos MySQL
Ejecute el script `sql/esquema.sql` en MySQL (crea la BD `fem`, las 10 tablas y los datos de prueba):
```bash
mysql -u root -p < sql/esquema.sql
```

### Paso 2: Configurar y Ejecutar el Backend Java
Las credenciales de BD y WhatsApp **no se escriben fijas en el código fuente**; se configuran en `backend/.env` o mediante variables de entorno:
```powershell
$env:DB_PASSWORD="tu_password_mysql"
cd backend
mvn spring-boot:run
```
*(Para envío real por WhatsApp soporta **Twilio** (`FEM_WHATSAPP_PROVIDER=TWILIO`), **Meta WhatsApp Cloud API** (`WHATSAPP_CLOUD`) o **CallMeBot** (`CALLMEBOT`); si no se configuran credenciales, opera automáticamente en modo `SIMULADO` mostrando el código en pantalla y en el log).*

### Paso 3: Ejecutar el Frontend React
```bash
cd frontend
npm install
npm run dev
```
Abra `http://localhost:5173` en su navegador.

---

## 4. Entregables Incluidos
- `sql/esquema.sql`: Esquema relacional completo (10 tablas) y datos de prueba.
- `sql/02_consultas.sql`: Consultas analíticas de la sección 6.2.
- `docs/modelo_er.pdf` y `docs/modelo_er.md`: Modelo Entidad-Relación en PDF y Markdown.
- `docs/evidencia_otp_whatsapp.md`: Evidencia del flujo OTP por WhatsApp (Twilio real y simulador).
- `docs/evidencia_pagare_firmado.pdf`: Pagaré de préstamo firmado por empleado y gerente (Esmeralda Riaño) exportado en PDF.
- `SUSTENTACION.md`: Guía de sustentación de 10 minutos con ubicación exacta de cada regla de negocio.

## 5. Vistas de los Módulos
- **Inicio (`InicioPage.jsx`):** KPIs generales, tarjetas de acceso rápido, líneas de crédito y guía interactiva `RF-01` a `RF-24`.
- **Empleados y Firmas (`EmpleadosPage.jsx`):** Directorio, buscador (`RF-03`), registro (`RF-01`/`RF-02`), borrado lógico (`RF-04`) y actualización con OTP (`RF-13`..`RF-16`).
- **Fondo y Ahorro (`FondoPage.jsx`):** Afiliación (`RF-05`), aportes (`RF-06`) y modal Estado de Cuenta (`RF-07`).
- **Préstamos y OTP (`PrestamosPage.jsx`):** Parametrización (`RF-08`), solicitud con validación del 50% (`RF-09`/`RF-10`), tabla de amortización (`RF-11`), libranza (`RF-12`), doble firma (`RF-17`..`RF-20`) y descarga PDF (`RF-24`).
- **Nómina y Reportes (`NominaReportesPage.jsx`):** Liquidación mensual (`RF-21`), consolidado (`RF-22`) y gráficos de barras por tipo y estado (`RF-23`).
