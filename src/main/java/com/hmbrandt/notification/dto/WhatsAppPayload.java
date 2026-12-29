package com.hmbrandt.notification.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Cuerpo de POST /{phone-number-id}/messages de la WhatsApp Cloud API de Meta. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WhatsAppPayload(
        @JsonProperty("messaging_product") String messagingProduct,
        String to,
        String type,
        Text text,
        Template template
) {
    public record Text(String body) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Template(String name, Language language, List<Component> components) {}

    public record Language(String code) {}

    public record Component(String type, List<Parameter> parameters) {}

    public record Parameter(String type, String text) {}

    public static WhatsAppPayload text(String to, String body) {
        return new WhatsAppPayload("whatsapp", to, "text", new Text(body), null);
    }

    public static WhatsAppPayload template(String to, String name, String languageCode, List<String> params) {
        List<Component> components = (params == null || params.isEmpty())
                ? null
                : List.of(new Component("body",
                        params.stream().map(p -> new Parameter("text", p)).toList()));
        return new WhatsAppPayload("whatsapp", to, "template", null,
                new Template(name, new Language(languageCode), components));
    }
}
