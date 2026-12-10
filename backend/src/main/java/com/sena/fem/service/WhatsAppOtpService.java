package com.sena.fem.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * PARA QUÉ SIRVE ESTA CLASE (WhatsAppOtpService.java):
 * Gestiona la generación y envío de códigos OTP de 6 dígitos por WhatsApp usando Twilio (Sección 7, RF-14, RF-18, RF-19).
 *
 * QUÉ HACE:
 * 1. Genera un código aleatorio seguro de 6 dígitos (entre 100000 y 999999).
 * 2. Normaliza el número celular colombiano agregando el prefijo '57' si tiene 10 dígitos.
 * 3. Envía el mensaje real por WhatsApp mediante una petición HTTP POST a la API REST de Twilio.
 * 4. Si faltan credenciales o falla la red, respalda automáticamente en modo SIMULADO para no bloquear el sistema.
 */
@Service
public class WhatsAppOtpService {

    // Logger para registrar en consola el resultado del envío con Twilio
    private static final Logger log = LoggerFactory.getLogger(WhatsAppOtpService.class);

    // Generador criptográficamente seguro para códigos OTP de 6 dígitos
    private static final SecureRandom RANDOM = new SecureRandom();

    // Proveedor activo leído desde application.properties / .env (TWILIO o SIMULADO)
    @Value("${fem.whatsapp.provider:TWILIO}")
    private String provider;

    // Account SID de la cuenta Twilio
    @Value("${fem.whatsapp.twilio.account-sid:}")
    private String twilioAccountSid;

    // Auth Token secreto de Twilio (cargado desde backend/.env)
    @Value("${fem.whatsapp.twilio.auth-token:}")
    private String twilioAuthToken;

    // Número emisor del Sandbox de Twilio (whatsapp:+14155238886)
    @Value("${fem.whatsapp.twilio.from:whatsapp:+14155238886}")
    private String twilioFrom;

    // Sección 7: Genera código OTP aleatorio de 6 dígitos (100000 - 999999)
    public String generarOtp6Digitos() {
        int numero = 100000 + RANDOM.nextInt(900000);
        return String.valueOf(numero);
    }

    // Sección 7: Envía el código OTP al WhatsApp del firmante usando Twilio API
    public String enviarCodigo(String celular, String nombreDestinatario, String codigoOtp, String concepto) {

        // Construye el texto del mensaje que llegará al WhatsApp del empleado o gerente
        String mensaje = "FEM - Fondo de Empleados: Hola " + nombreDestinatario
                + ", su codigo de firma digital para " + concepto + " es: " + codigoOtp
                + ". Valido por 10 minutos.";

        // Limpia cualquier carácter no numérico del celular
        String numeroLimpio = celular != null ? celular.replaceAll("[^0-9]", "") : "";
        // Si es celular colombiano de 10 dígitos (ej. 3125832252), agrega el código de país '57'
        if (numeroLimpio.length() == 10 && numeroLimpio.startsWith("3")) {
            numeroLimpio = "57" + numeroLimpio;
        }

        // Verifica que el proveedor sea TWILIO y que existan las credenciales configuradas
        if ("TWILIO".equalsIgnoreCase(provider)
                && twilioAccountSid != null && !twilioAccountSid.isBlank()
                && twilioAuthToken != null && !twilioAuthToken.isBlank()) {
            try {
                // Endpoint oficial de Mensajes en la API REST de Twilio
                String url = "https://api.twilio.com/2010-04-01/Accounts/" + twilioAccountSid.trim() + "/Messages.json";
                // Formato requerido por Twilio para WhatsApp: whatsapp:+57XXXXXXXXXX
                String toWhatsApp = "whatsapp:+" + numeroLimpio;
                // Cuerpo en formato x-www-form-urlencoded con destinatario, remitente y mensaje
                String formBody = "To=" + URLEncoder.encode(toWhatsApp, StandardCharsets.UTF_8)
                        + "&From=" + URLEncoder.encode(twilioFrom.trim(), StandardCharsets.UTF_8)
                        + "&Body=" + URLEncoder.encode(mensaje, StandardCharsets.UTF_8);

                // Codifica AccountSID:AuthToken en Base64 para autenticación HTTP Basic
                String auth = Base64.getEncoder().encodeToString(
                        (twilioAccountSid.trim() + ":" + twilioAuthToken.trim()).getBytes(StandardCharsets.UTF_8));

                // Crea el cliente HTTP nativo de Java 21 y construye la petición POST
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Authorization", "Basic " + auth)
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(formBody, StandardCharsets.UTF_8))
                        .build();

                // Envía la petición a Twilio y recibe la respuesta HTTP
                HttpResponse<String> resp = client.send(request, HttpResponse.BodyHandlers.ofString());
                // Si Twilio responde 2xx (201 Created), el mensaje quedó en cola para entrega real
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    log.info("[WhatsApp Twilio] Enviado a {} - status={}", toWhatsApp, resp.statusCode());
                    return "ENVIADO_TWILIO";
                }
                // Si Twilio devuelve error (ej. credenciales inválidas), registra advertencia y pasa a simulado
                log.warn("[WhatsApp Twilio] Error status={} body={}. Se registra en modo simulado.", resp.statusCode(), resp.body());
            } catch (Exception ex) {
                // Si no hay internet o falla la conexión, registra el error y pasa a simulado
                log.warn("[WhatsApp Twilio] Excepción enviando a {}: {}. Se registra en modo simulado.", numeroLimpio, ex.getMessage());
            }
        }

        // Respaldo en modo simulado: imprime el mensaje y código en el log del servidor
        log.info("[WhatsApp SIMULADO] Para: {} ({}) | Mensaje: {}", nombreDestinatario, celular, mensaje);
        return "SIMULADO";
    }
}
