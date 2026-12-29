package com.hmbrandt.notification.service;

import com.hmbrandt.notification.dto.WhatsAppRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WhatsAppServiceTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private WhatsAppService service;

    @BeforeEach
    void setUp() {
        service = new WhatsAppService();
        ReflectionTestUtils.setField(service, "defaultTemplateName", "notificacion_general");
        ReflectionTestUtils.setField(service, "defaultTemplateLanguage", "es_MX");
    }

    private void assertJson(Object payload, String expected) {
        assertThat(mapper.readTree(mapper.writeValueAsString(payload))).isEqualTo(mapper.readTree(expected));
    }

    @Test
    void buildsTextPayload() {
        var payload = service.buildPayload(new WhatsAppRequest("5215512345678", "hola", null, null), "5215512345678");
        assertJson(payload, """
                {"messaging_product":"whatsapp","to":"5215512345678","type":"text","text":{"body":"hola"}}
                """);
    }

    @Test
    void buildsTemplatePayloadWithDefaultTemplate() {
        var request = new WhatsAppRequest("5215512345678", null, null, List.of("Carlos", "Pedido 123 enviado"));
        assertJson(service.buildPayload(request, "5215512345678"), """
                {"messaging_product":"whatsapp","to":"5215512345678","type":"template",
                 "template":{"name":"notificacion_general","language":{"code":"es_MX"},
                   "components":[{"type":"body","parameters":[
                     {"type":"text","text":"Carlos"},{"type":"text","text":"Pedido 123 enviado"}]}]}}
                """);
    }

    @Test
    void buildsTemplatePayloadWithoutParams() {
        var request = new WhatsAppRequest("5215512345678", null, "hello_world", null);
        assertJson(service.buildPayload(request, "5215512345678"), """
                {"messaging_product":"whatsapp","to":"5215512345678","type":"template",
                 "template":{"name":"hello_world","language":{"code":"es_MX"}}}
                """);
    }

    @Test
    void parsesAndNormalizesRecipients() {
        assertThat(WhatsAppService.parseRecipients("+52 155 1234 5678, 5215587654321 ,"))
                .containsExactly("5215512345678", "5215587654321");
    }

    @Test
    void masksNumbers() {
        assertThat(WhatsAppService.mask("5215512345678")).isEqualTo("52155****5678");
    }
}
