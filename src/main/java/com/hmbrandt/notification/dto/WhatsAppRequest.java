package com.hmbrandt.notification.dto;

import java.util.List;

/**
 * Petición que envía el servicio cliente.
 *
 * @param to             uno o varios números separados por coma, formato E.164 (ej. 5215512345678)
 * @param message        texto libre (solo se entrega si el destinatario escribió en las últimas 24 h)
 * @param templateName   plantilla aprobada por Meta; si es null se usa la plantilla por defecto
 * @param templateParams valores para las variables {{1}}, {{2}}... de la plantilla
 */
public record WhatsAppRequest(
        String to,
        String message,
        String templateName,
        List<String> templateParams
) {
    /** Se envía como plantilla si se indicó plantilla o parámetros; si no, como texto libre. */
    public boolean isTemplate() {
        return (templateName != null && !templateName.isBlank())
                || (templateParams != null && !templateParams.isEmpty());
    }
}
