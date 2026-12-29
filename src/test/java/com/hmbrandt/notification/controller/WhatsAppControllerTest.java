package com.hmbrandt.notification.controller;

import com.hmbrandt.notification.service.WhatsAppService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WhatsAppController.class)
class WhatsAppControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WhatsAppService whatsAppService;

    private org.springframework.test.web.servlet.ResultActions postJson(String body) throws Exception {
        return mockMvc.perform(post("/api/v2/notifications/whatsapp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void acceptsTemplateRequest() throws Exception {
        postJson("""
                {"to":"5215512345678","templateParams":["Pedido 123 enviado"]}
                """).andExpect(status().isAccepted()).andExpect(jsonPath("$.status").value("queued"));
        verify(whatsAppService).processAndSend(any());
    }

    @Test
    void acceptsTextRequest() throws Exception {
        postJson("""
                {"to":"5215512345678","message":"hola"}
                """).andExpect(status().isAccepted());
    }

    @Test
    void rejectsRequestWithoutContent() throws Exception {
        postJson("""
                {"to":"5215512345678"}
                """).andExpect(status().isBadRequest());
        verify(whatsAppService, never()).processAndSend(any());
    }

    @Test
    void rejectsMissingOrInvalidNumber() throws Exception {
        postJson("""
                {"message":"hola"}
                """).andExpect(status().isBadRequest());
        postJson("""
                {"to":"abc","message":"hola"}
                """).andExpect(status().isBadRequest());
        verify(whatsAppService, never()).processAndSend(any());
    }
}
