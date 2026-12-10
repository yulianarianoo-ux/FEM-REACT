# Modelo Entidad-Relación — Fondo de Empleados FEM

```mermaid
erDiagram
    CARGO ||--o{ EMPLEADO : ocupa
    EMPLEADO ||--o| AFILIACION : tiene
    AFILIACION ||--o{ APORTE : registra
    TIPO_PRESTAMO ||--o{ PRESTAMO : clasifica
    EMPLEADO ||--o{ PRESTAMO : solicita
    PRESTAMO ||--o{ PLAN_PAGO : genera
    EMPLEADO ||--o{ ACTUALIZACION_EMPLEADO : solicita
    EMPLEADO ||--o{ DESCUENTO_NOMINA : recibe
    PRESTAMO ||--o{ DESCUENTO_NOMINA : origina
    PRESTAMO ||--o{ FIRMA : "firma (doc_tipo='prestamo')"
    ACTUALIZACION_EMPLEADO ||--o{ FIRMA : "firma (doc_tipo='actualizacion_datos')"
```

## Tablas del Sistema
1. `cargo`: Catálogo de cargos y salarios base.
2. `empleado`: Datos personales, documento único, celular WhatsApp único y borrado lógico (`activo`).
3. `afiliacion`: Relación 1:1 con empleado, aporte mensual pactado y saldo acumulado.
4. `aporte`: Historial de aportes mensuales al fondo.
5. `tipo_prestamo`: Parametrización de líneas (Vehículo, Libre, Educativo, Libranza).
6. `prestamo`: Solicitudes, tasa, cuota fija francesa, libranza y estado (`solicitado`, `aprobado`, `en_pago`, `pagado`).
7. `plan_pago`: Tabla de amortización mes a mes.
8. `actualizacion_empleado`: Cambios pendientes de firma OTP antes de aplicarse a `empleado`.
9. `firma`: Registro polimórfico de códigos OTP por WhatsApp, intentos fallidos, envío, firma y estado.
10. `descuento_nomina`: Liquidación de aportes y cuotas de préstamos aprobados por período.
