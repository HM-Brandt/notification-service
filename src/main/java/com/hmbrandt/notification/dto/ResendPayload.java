package com.hmbrandt.notification.dto;

import java.util.List;

public record ResendPayload(
        String from,
        List<String> to,
        String subject,
        String html
) {
}
