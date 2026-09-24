package com.hmbrandt.notification.dto;

public record EmailRequest(
        String to,
        String subject,
        String htmlContent,
        String from
) {
}
