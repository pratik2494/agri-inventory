package com.pratik.agriinventory.whatsapp.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.pratik.agriinventory.whatsapp.config.WhatsAppProperties;
import com.pratik.agriinventory.whatsapp.service.ConversationService;
import com.pratik.agriinventory.whatsapp.service.IncomingMessage;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/whatsapp")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "WhatsApp", description = "Meta WhatsApp Cloud API webhook — public, not JWT-protected")
public class WhatsAppWebhookController {

    private final WhatsAppProperties properties;
    private final ConversationService conversationService;

    /**
     * Meta calls this once, when you save the webhook config in the
     * developer console, to confirm you control this endpoint.
     */
    @GetMapping("/webhook")
    public ResponseEntity<String> verify(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {

        if ("subscribe".equals(mode) && properties.verifyToken().equals(token)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(403).build();
    }

    /**
     * Meta POSTs every inbound message and status update here.
     * Always return 200 quickly — Meta retries aggressively on non-2xx responses.
     */
    @PostMapping("/webhook")
    public ResponseEntity<Void> receive(@RequestBody JsonNode payload) {
        try {
            for (JsonNode entry : payload.path("entry")) {
                for (JsonNode change : entry.path("changes")) {
                    JsonNode value = change.path("value");
                    for (JsonNode message : value.path("messages")) {
                        IncomingMessage incoming = parse(message);
                        if (incoming != null) {
                            conversationService.handle(incoming);
                        }
                    }
                    // value.path("statuses") holds delivery/read receipts — intentionally ignored.
                }
            }
        } catch (Exception ex) {
            // Never let a parsing hiccup surface as a non-2xx to Meta — just log and move on.
            log.error("Error processing WhatsApp webhook payload", ex);
        }
        return ResponseEntity.ok().build();
    }

    private IncomingMessage parse(JsonNode message) {
        String from = message.path("from").asText(null);
        if (from == null) return null;

        // Normalize to the same format AppUser.whatsappNumber is stored in (bare digits, no '+').
        from = from.replaceFirst("^\\+", "");

        String type = message.path("type").asText("text");

        switch (type) {
            case "text" -> {
                return new IncomingMessage(from, "text", message.path("text").path("body").asText(""), null, null, null);
            }
            case "interactive" -> {
                JsonNode interactive = message.path("interactive");
                String interactiveType = interactive.path("type").asText("");
                JsonNode reply = interactiveType.equals("list_reply")
                        ? interactive.path("list_reply")
                        : interactive.path("button_reply");
                return new IncomingMessage(from, "interactive", reply.path("id").asText(""), reply.path("title").asText(""), null, null);
            }
            case "location" -> {
                JsonNode location = message.path("location");
                double lat = location.path("latitude").asDouble();
                double lon = location.path("longitude").asDouble();
                return new IncomingMessage(from, "location", null, null, lat, lon);
            }
            default -> {
                log.debug("Ignoring unsupported WhatsApp message type: {}", type);
                return null;
            }
        }
    }
}
