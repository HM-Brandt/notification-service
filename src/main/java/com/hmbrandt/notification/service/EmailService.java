package com.hmbrandt.notification.service;

import com.hmbrandt.notification.dto.*;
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
import java.util.List;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Value("${brevo.api.url}")
    private String apiUrl;

    @Value("${brevo.api.key}")
    private String apiKey;

    @Value("${brevo.from.email}")
    private String defaultFromEmail;

    @Value("${brevo.from.name}")
    private String defaultFromName;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Async
    public void processAndSendEmail(EmailRequest request) {
        try {
            BrevoSender sender = new BrevoSender(defaultFromName, defaultFromEmail);
            BrevoRecipient recipient = new BrevoRecipient(request.to(), null);

            BrevoPayload payload = new BrevoPayload(
                    sender,
                    List.of(recipient),
                    request.subject(),
                    request.htmlContent()
            );

            String jsonBody = objectMapper.writeValueAsString(payload);

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("api-key", apiKey) // Brevo usa 'api-key' en lugar de 'Authorization: Bearer'
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("Email successfully sent via Brevo to {}. Response: {}", request.to(), response.body());
            } else {
                log.error("Fallo al enviar correo a {} vía Brevo. Código HTTP: {}, Response: {}",
                        request.to(), response.statusCode(), response.body());
            }

        } catch (Exception e) {
            log.error("Exception while trying to process email for {}", request.to(), e);
        }
    }
}
