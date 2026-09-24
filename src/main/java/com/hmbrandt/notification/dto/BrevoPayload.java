package com.hmbrandt.notification.dto;

import java.util.List;

public record BrevoPayload(
        BrevoSender sender,
        List<BrevoRecipient> to,
        String subject,
        String htmlContent
) {}
