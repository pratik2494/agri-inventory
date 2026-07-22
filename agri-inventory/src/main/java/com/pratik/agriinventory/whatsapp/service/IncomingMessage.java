package com.pratik.agriinventory.whatsapp.service;

public record IncomingMessage(
        String fromWhatsappNumber,
        String type,           // "text", "interactive", "location"
        String text,           // raw text body, or the interactive reply id
        String interactiveTitle, // display title of the interactive reply, if any
        Double latitude,
        Double longitude
) {
}
