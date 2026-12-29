package com.hmbrandt.notification.controller;

import com.hmbrandt.notification.dto.WhatsAppRequest;
import com.hmbrandt.notification.service.WhatsAppService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v2/notifications")
public class WhatsAppController {
    private final WhatsAppService whatsAppService;

    public WhatsAppController(WhatsAppService whatsAppService) {
        this.whatsAppService = whatsAppService;
    }

    @PostMapping("/whatsapp")
    public ResponseEntity<Map<String, String>> sendWhatsApp(@RequestBody WhatsAppRequest request) {
        List<String> recipients = WhatsAppService.parseRecipients(request.to());
        if (recipients.isEmpty()) {
            return badRequest("'to' is required");
        }
        List<String> invalid = recipients.stream().filter(n -> !WhatsAppService.isValidNumber(n)).toList();
        if (!invalid.isEmpty()) {
            return badRequest("Invalid phone number(s), use E.164 digits like 5215512345678: " + invalid);
        }
        if (!request.isTemplate() && (request.message() == null || request.message().isBlank())) {
            return badRequest("Provide 'message' or 'templateParams'");
        }

        whatsAppService.processAndSend(request);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("status", "queued", "message", "WhatsApp notification queued for processing"));
    }

    private static ResponseEntity<Map<String, String>> badRequest(String message) {
        return ResponseEntity.badRequest().body(Map.of("status", "error", "message", message));
    }
}
