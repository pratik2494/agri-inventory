package com.pratik.agriinventory.whatsapp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "whatsapp")
public record WhatsAppProperties(
        String verifyToken,
        String accessToken,
        String phoneNumberId,
        String apiVersion
) {
    public WhatsAppProperties {
        if (apiVersion == null || apiVersion.isBlank()) {
            apiVersion = "v21.0";
        }
    }
}
