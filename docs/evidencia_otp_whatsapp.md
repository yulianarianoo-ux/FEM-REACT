# Evidencia de Firma Digital OTP por WhatsApp (Sección 7)

El sistema implementa el flujo completo de firma con código OTP de 6 dígitos por WhatsApp tanto para **actualización de datos (`RF-13` a `RF-16`)** como para **doble firma de préstamos (`RF-17` a `RF-20`)**:

1. **Generación y almacenamiento (`FirmaService.java`):**
   - Código aleatorio de 6 dígitos (`100000`–`999999`) con `SecureRandom`.
   - Registro en la tabla `firma` con `estado = 'pendiente'`, `enviado_el = NOW()` e `intentos_fallidos = 0`.
2. **Envío real con Twilio WhatsApp API (`WhatsAppOtpService.java`):**
   - Petición HTTP `POST` a `https://api.twilio.com/2010-04-01/Accounts/{SID}/Messages.json` desde el emisor Sandbox `whatsapp:+14155238886`.
   - Normalización automática de prefijo `+57` para celulares colombianos.
   - Pruebas reales verificadas con estado `delivered` hacia:
     - Empleado: `whatsapp:+573125832252`
     - Gerente (Esmeralda Riaño): `whatsapp:+573213983739`
3. **Validación de seguridad:**
   - Vigencia máxima de **10 minutos** (si expira, pasa a estado `vencido`).
   - Máximo **3 intentos fallidos** (al tercer fallo invalida el código anterior y reenvía un nuevo OTP automáticamente).
   - Respaldo automático a modo `SIMULADO` en pantalla y consola cuando no hay credenciales configuradas.
