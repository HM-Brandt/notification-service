package com.hmbrandt.notification.service;

import com.hmbrandt.notification.dto.WhatsAppPayload;
import com.hmbrandt.notification.dto.WhatsAppRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class WhatsAppService {
    private static final Logger log = LoggerFactory.getLogger(WhatsAppService.class);

    private static final Pattern E164_DIGITS = Pattern.compile("\\d{8,15}");
    private static final int MAX_RETRIES = 2;
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    @Value("${whatsapp.api.url}")
    private String apiUrl;

    @Value("${whatsapp.api.version}")
    private String apiVersion;

    @Value("${whatsapp.api.phone-number-id}")
    private String phoneNumberId;

    @Value("${whatsapp.api.token}")
    private String token;

    @Value("${whatsapp.default-template.name}")
    private String defaultTemplateName;

    @Value("${whatsapp.default-template.language}")
    private String defaultTemplateLanguage;

    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** Separa por comas y normaliza (quita '+', espacios y guiones). */
    public static List<String> parseRecipients(String to) {
        if (to == null) {
            return List.of();
        }
        return Arrays.stream(to.split(","))
                .map(n -> n.replaceAll("[\\s+\\-()]", ""))
                .filter(n -> !n.isEmpty())
                .toList();
    }

    public static boolean isValidNumber(String number) {
        return E164_DIGITS.matcher(number).matches();
    }

    @Async
    public void processAndSend(WhatsAppRequest request) {
        for (String number : parseRecipients(request.to())) {
            try {
                sendToRecipient(buildPayload(request, number));
            } catch (Exception e) {
                log.error("Exception while sending WhatsApp to {}", mask(number), e);
            }
        }
    }

    WhatsAppPayload buildPayload(WhatsAppRequest request, String number) {
        if (request.isTemplate()) {
            String name = (request.templateName() == null || request.templateName().isBlank())
                    ? defaultTemplateName
                    : request.templateName();
            return WhatsAppPayload.template(number, name, defaultTemplateLanguage, request.templateParams());
        }
        return WhatsAppPayload.text(number, request.message());
    }

    private void sendToRecipient(WhatsAppPayload payload) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(payload);
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl + "/" + apiVersion + "/" + phoneNumberId + "/messages"))
                .timeout(TIMEOUT)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        String masked = mask(payload.to());
        for (int attempt = 0; ; attempt++) {
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status >= 200 && status < 300) {
                String messageId = objectMapper.readTree(response.body())
                        .path("messages").path(0).path("id").asString();
                log.info("WhatsApp {} sent to {}. Message id: {}", payload.type(), masked, messageId);
                return;
            }

            boolean retryable = status == 429 || status >= 500;
            if (retryable && attempt < MAX_RETRIES) {
                log.warn("WhatsApp to {} failed with HTTP {} (attempt {}), retrying", masked, status, attempt + 1);
                Thread.sleep(2000L * (attempt + 1));
                continue;
            }

            log.error("WhatsApp failed to send to {}. HTTP code: {}, Response: {}", masked, status, response.body());
            return;
        }
    }

    static String mask(String number) {
        if (number == null || number.length() <= 8) {
            return "****";
        }
        return number.substring(0, 5) + "****" + number.substring(number.length() - 4);
    }
}
