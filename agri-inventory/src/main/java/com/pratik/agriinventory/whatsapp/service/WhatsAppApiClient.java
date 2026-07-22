package com.pratik.agriinventory.whatsapp.service;

import com.pratik.agriinventory.whatsapp.config.WhatsAppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thin wrapper over Meta's WhatsApp Cloud API "send message" endpoint.
 * Docs: https://developers.facebook.com/docs/whatsapp/cloud-api/reference/messages
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppApiClient {

    private final WhatsAppProperties properties;

    private RestClient client() {
        String baseUrl = "https://graph.facebook.com/" + properties.apiVersion()
                + "/" + properties.phoneNumberId();

        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + properties.accessToken())
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public void sendText(String toWhatsappNumber, String body) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", toWhatsappNumber);
        payload.put("type", "text");
        payload.put("text", Map.of("body", body));

        post(payload, toWhatsappNumber);
    }

    /**
     * Sends an interactive "list" message — used for the language and product menus.
     * rows: list of [id, title] pairs, max 10 per WhatsApp's own limit.
     */
    public void sendList(String toWhatsappNumber, String bodyText, String buttonLabel,
                          String sectionTitle, List<String[]> rows) {

        List<Map<String, String>> rowPayload = rows.stream()
                .map(r -> Map.of("id", r[0], "title", r[1]))
                .toList();

        Map<String, Object> action = Map.of(
                "button", buttonLabel,
                "sections", List.of(Map.of("title", sectionTitle, "rows", rowPayload))
        );

        Map<String, Object> interactive = new LinkedHashMap<>();
        interactive.put("type", "list");
        interactive.put("body", Map.of("text", bodyText));
        interactive.put("action", action);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", toWhatsappNumber);
        payload.put("type", "interactive");
        payload.put("interactive", interactive);

        post(payload, toWhatsappNumber);
    }

    private void post(Map<String, Object> payload, String toWhatsappNumber) {
        try {
            client().post()
                    .uri("/messages")
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            // Don't let a WhatsApp API hiccup take down webhook processing —
            // log it and move on; the farmer can just retry their message.
            log.error("Failed to send WhatsApp message to {}", toWhatsappNumber, ex);
        }
    }
}
