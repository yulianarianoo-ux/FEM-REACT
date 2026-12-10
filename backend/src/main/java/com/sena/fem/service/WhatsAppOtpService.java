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
 * Gestiona la generación y envío de códigos OTP de 6 dígitos por WhatsApp (Sección 7 y RF-14, RF-18, RF-19).
 *
 * QUÉ HACE:
 * 1. Genera un código aleatorio seguro de 6 dígitos (100000–999999).
 * 2. Soporta 4 proveedores configurables en application.properties (fem.whatsapp.provider):
 *    - WHATSAPP_CLOUD: Envío real mediante Meta WhatsApp Cloud API (Graph API).
 *    - TWILIO: Envío real mediante Twilio WhatsApp API.
 *    - CALLMEBOT: Envío real gratuito mediante CallMeBot.
 *    - SIMULADO (por defecto): Registra en log y muestra el código en pantalla.
 */
@Service
public class WhatsAppOtpService {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppOtpService.class);

    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${fem.whatsapp.provider:SIMULADO}")
    private String provider;

    @Value("${fem.whatsapp.callmebot-apikey:}")
    private String callmebotApiKey;

    @Value("${fem.whatsapp.cloud.token:}")
    private String cloudToken;

    @Value("${fem.whatsapp.cloud.phone-number-id:}")
    private String cloudPhoneNumberId;

    @Value("${fem.whatsapp.twilio.account-sid:}")
    private String twilioAccountSid;

    @Value("${fem.whatsapp.twilio.auth-token:}")
    private String twilioAuthToken;

    @Value("${fem.whatsapp.twilio.from:whatsapp:+14155238886}")
    private String twilioFrom;

    // Sección 7: Genera código OTP aleatorio de 6 dígitos
    public String generarOtp6Digitos() {
        int numero = 100000 + RANDOM.nextInt(900000);
        return String.valueOf(numero);
    }

    // Sección 7: Envía el mensaje por WhatsApp (Cloud API, Twilio, CallMeBot o modo SIMULADO)
    public String enviarCodigo(String celular, String nombreDestinatario, String codigoOtp, String concepto) {

        String mensaje = "FEM - Fondo de Empleados: Hola " + nombreDestinatario
                + ", su codigo de firma digital para " + concepto + " es: " + codigoOtp
                + ". Valido por 10 minutos.";

        String numeroLimpio = celular != null ? celular.replaceAll("[^0-9]", "") : "";
        if (numeroLimpio.length() == 10 && numeroLimpio.startsWith("3")) {
            numeroLimpio = "57" + numeroLimpio;
        }

        if ("WHATSAPP_CLOUD".equalsIgnoreCase(provider)
                && cloudToken != null && !cloudToken.isBlank()
                && cloudPhoneNumberId != null && !cloudPhoneNumberId.isBlank()) {
            try {
                String url = "https://graph.facebook.com/v21.0/" + cloudPhoneNumberId.trim() + "/messages";
                String jsonBody = "{\"messaging_product\":\"whatsapp\",\"to\":\"" + escapeJson(numeroLimpio)
                        + "\",\"type\":\"text\",\"text\":{\"body\":\"" + escapeJson(mensaje) + "\"}}";

                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Authorization", "Bearer " + cloudToken.trim())
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                        .build();

                HttpResponse<String> resp = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    log.info("[WhatsApp Cloud API] Enviado a {} - status={}", numeroLimpio, resp.statusCode());
                    return "ENVIADO_WHATSAPP_CLOUD";
                }
                log.warn("[WhatsApp Cloud API] Error status={} body={}. Se registra en modo simulado.", resp.statusCode(), resp.body());
            } catch (Exception ex) {
                log.warn("[WhatsApp Cloud API] Excepción enviando a {}: {}. Se registra en modo simulado.", numeroLimpio, ex.getMessage());
            }
        }

        if ("TWILIO".equalsIgnoreCase(provider)
                && twilioAccountSid != null && !twilioAccountSid.isBlank()
                && twilioAuthToken != null && !twilioAuthToken.isBlank()) {
            try {
                String url = "https://api.twilio.com/2010-04-01/Accounts/" + twilioAccountSid.trim() + "/Messages.json";
                String toWhatsApp = "whatsapp:+" + numeroLimpio;
                String formBody = "To=" + URLEncoder.encode(toWhatsApp, StandardCharsets.UTF_8)
                        + "&From=" + URLEncoder.encode(twilioFrom.trim(), StandardCharsets.UTF_8)
                        + "&Body=" + URLEncoder.encode(mensaje, StandardCharsets.UTF_8);

                String auth = Base64.getEncoder().encodeToString(
                        (twilioAccountSid.trim() + ":" + twilioAuthToken.trim()).getBytes(StandardCharsets.UTF_8));

                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Authorization", "Basic " + auth)
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(formBody, StandardCharsets.UTF_8))
                        .build();

                HttpResponse<String> resp = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    log.info("[WhatsApp Twilio] Enviado a {} - status={}", toWhatsApp, resp.statusCode());
                    return "ENVIADO_TWILIO";
                }
                log.warn("[WhatsApp Twilio] Error status={} body={}. Se registra en modo simulado.", resp.statusCode(), resp.body());
            } catch (Exception ex) {
                log.warn("[WhatsApp Twilio] Excepción enviando a {}: {}. Se registra en modo simulado.", numeroLimpio, ex.getMessage());
            }
        }

        if ("CALLMEBOT".equalsIgnoreCase(provider) && callmebotApiKey != null && !callmebotApiKey.isBlank()) {
            try {
                String url = "https://api.callmebot.com/whatsapp.php?phone="
                        + URLEncoder.encode(numeroLimpio, StandardCharsets.UTF_8)
                        + "&text=" + URLEncoder.encode(mensaje, StandardCharsets.UTF_8)
                        + "&apikey=" + URLEncoder.encode(callmebotApiKey.trim(), StandardCharsets.UTF_8);

                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
                HttpResponse<String> resp = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    log.info("[WhatsApp CallMeBot] Enviado a {} - status={}", numeroLimpio, resp.statusCode());
                    return "ENVIADO_CALLMEBOT";
                }
                log.warn("[WhatsApp CallMeBot] Error status={} body={}. Se registra en modo simulado.", resp.statusCode(), resp.body());
            } catch (Exception ex) {
                log.warn("[WhatsApp CallMeBot] Error enviando a {}: {}. Se registra en modo simulado.", numeroLimpio, ex.getMessage());
            }
        }

        log.info("[WhatsApp SIMULADO] Para: {} ({}) | Mensaje: {}", nombreDestinatario, celular, mensaje);
        return "SIMULADO";
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
