package com.hmbrandt.notification.controller;

import com.hmbrandt.notification.dto.EmailRequest;
import com.hmbrandt.notification.service.EmailService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v2/notifications")
public class EmailController {
    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/email")
    public ResponseEntity<Map<String, String>> sendEmail(@RequestBody EmailRequest request) {
        // Delegar al servicio asíncrono
        emailService.processAndSendEmail(request);

        // Responder de inmediato sin bloquear
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("status", "queued", "message", "Notification queued for processing"));
    }
}
