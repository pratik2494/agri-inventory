package com.pratik.agriinventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.pratik.agriinventory.whatsapp.config.WhatsAppProperties;

@SpringBootApplication
@EnableConfigurationProperties(WhatsAppProperties.class)
public class AgriInventoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgriInventoryApplication.class, args);
    }

}
