package com.hmbrandt.notification.config;

import com.hmbrandt.notification.controller.WhatsAppController;
import com.hmbrandt.notification.service.WhatsAppService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WhatsAppController.class)
@TestPropertySource(properties = "notification.api-key=secret")
class ApiKeyFilterTest {

    private static final String BODY = """
            {"to":"5215512345678","message":"hola"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WhatsAppService whatsAppService;

    @Test
    void rejectsWithoutKey() throws Exception {
        mockMvc.perform(post("/api/v2/notifications/whatsapp").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsWrongKey() throws Exception {
        mockMvc.perform(post("/api/v2/notifications/whatsapp").header(ApiKeyFilter.HEADER, "nope")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void acceptsCorrectKey() throws Exception {
        mockMvc.perform(post("/api/v2/notifications/whatsapp").header(ApiKeyFilter.HEADER, "secret")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isAccepted());
    }
}
