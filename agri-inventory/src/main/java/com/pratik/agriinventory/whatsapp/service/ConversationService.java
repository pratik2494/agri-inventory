package com.pratik.agriinventory.whatsapp.service;

import com.pratik.agriinventory.inventory.entity.Inventory;
import com.pratik.agriinventory.inventory.repository.InventoryRepository;
import com.pratik.agriinventory.product.entity.Product;
import com.pratik.agriinventory.product.repository.ProductRepository;
import com.pratik.agriinventory.user.entity.AppUser;
import com.pratik.agriinventory.user.repository.AppUserRepository;
import com.pratik.agriinventory.whatsapp.entity.ConversationHistory;
import com.pratik.agriinventory.whatsapp.entity.ConversationStep;
import com.pratik.agriinventory.whatsapp.entity.WhatsappSession;
import com.pratik.agriinventory.whatsapp.repository.ConversationHistoryRepository;
import com.pratik.agriinventory.whatsapp.repository.WhatsappSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
public class ConversationService {

    private final AppUserRepository userRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final WhatsappSessionRepository sessionRepository;
    private final ConversationHistoryRepository historyRepository;
    private final WhatsAppApiClient whatsAppApiClient;

    private static final Pattern QUANTITY_PATTERN =
            Pattern.compile("^\\s*(\\d+(?:\\.\\d+)?)\\s*([a-zA-Z]+)?\\s*$");

    public void handle(IncomingMessage incoming) {
        String phone = incoming.fromWhatsappNumber();

        AppUser user = userRepository.findByWhatsappNumber(phone)
                .orElseGet(() -> userRepository.save(
                        AppUser.builder().whatsappNumber(phone).language("en").build()));

        boolean isNewSession = sessionRepository.findByWhatsappNumber(phone).isEmpty();
        WhatsappSession session = sessionRepository.findByWhatsappNumber(phone)
                .orElseGet(() -> WhatsappSession.builder().whatsappNumber(phone).build());

        String responseSent;

        if (isNewSession) {
            responseSent = sendLanguageMenu(phone);
        } else {
            responseSent = switch (session.getStep()) {
                case AWAITING_LANGUAGE -> handleLanguageStep(user, session, incoming);
                case AWAITING_PRODUCT -> handleProductStep(session, incoming);
                case AWAITING_PRODUCT_NAME -> handleProductNameStep(session, incoming);
                case AWAITING_QUANTITY -> handleQuantityStep(session, incoming);
                case AWAITING_VILLAGE -> handleVillageStep(session, incoming);
                case AWAITING_LOCATION -> handleLocationStep(user, session, incoming);
            };
        }

        sessionRepository.save(session);

        historyRepository.save(ConversationHistory.builder()
                .whatsappNumber(phone)
                .message(incoming.text() != null ? incoming.text() : incoming.type())
                .response(responseSent)
                .build());
    }

    // ---- Step handlers -----------------------------------------------

    private String handleLanguageStep(AppUser user, WhatsappSession session, IncomingMessage incoming) {
        String choice = incoming.text() == null ? "" : incoming.text().trim().toLowerCase();
        String language = switch (choice) {
            case "lang_en", "1", "english" -> "en";
            case "lang_hi", "2", "hindi", "हिंदी" -> "hi";
            case "lang_kn", "3", "kannada", "ಕನ್ನಡ" -> "kn";
            default -> null;
        };

        if (language == null) {
            return sendLanguageMenu(user.getWhatsappNumber());
        }

        user.setLanguage(language);
        userRepository.save(user);
        session.setStep(ConversationStep.AWAITING_PRODUCT);
        return sendProductMenu(user.getWhatsappNumber());
    }

    private String handleProductStep(WhatsappSession session, IncomingMessage incoming) {
        String choice = incoming.text() == null ? "" : incoming.text().trim();

        if (choice.equalsIgnoreCase("other") || choice.equalsIgnoreCase("product_other")) {
            session.setStep(ConversationStep.AWAITING_PRODUCT_NAME);
            String msg = "No problem — please type the product name.";
            whatsAppApiClient.sendText(session.getWhatsappNumber(), msg);
            return msg;
        }

        Product product = resolveProductChoice(choice);
        if (product == null) {
            return sendProductMenu(session.getWhatsappNumber());
        }

        session.setSelectedProduct(product);
        session.setStep(ConversationStep.AWAITING_QUANTITY);
        String msg = "How much " + product.getName() + "? (example: 250 KG)";
        whatsAppApiClient.sendText(session.getWhatsappNumber(), msg);
        return msg;
    }

    private Product resolveProductChoice(String choice) {
        // Interactive list replies come back as "product_<id>"; text fallback matches by name.
        if (choice.startsWith("product_")) {
            try {
                Long id = Long.parseLong(choice.substring("product_".length()));
                return productRepository.findById(id).orElse(null);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return productRepository.findByNameIgnoreCase(choice).orElse(null);
    }

    private String handleProductNameStep(WhatsappSession session, IncomingMessage incoming) {
        String name = incoming.text() == null ? "" : incoming.text().trim();
        if (name.isBlank()) {
            String msg = "Please type the product name.";
            whatsAppApiClient.sendText(session.getWhatsappNumber(), msg);
            return msg;
        }

        Product product = productRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> productRepository.save(
                        Product.builder().name(capitalize(name)).active(true).build()));

        session.setSelectedProduct(product);
        session.setPendingProductName(null);
        session.setStep(ConversationStep.AWAITING_QUANTITY);
        String msg = "Got it — " + product.getName() + ". How much do you have? (example: 250 KG)";
        whatsAppApiClient.sendText(session.getWhatsappNumber(), msg);
        return msg;
    }

    private String handleQuantityStep(WhatsappSession session, IncomingMessage incoming) {
        String text = incoming.text() == null ? "" : incoming.text().trim();
        Matcher matcher = QUANTITY_PATTERN.matcher(text);

        if (!matcher.matches()) {
            String msg = "Please enter a number, for example: 250 KG";
            whatsAppApiClient.sendText(session.getWhatsappNumber(), msg);
            return msg;
        }

        session.setQuantity(new BigDecimal(matcher.group(1)));
        session.setUnit(matcher.group(2) != null ? matcher.group(2).toUpperCase() : "KG");
        session.setStep(ConversationStep.AWAITING_VILLAGE);

        String msg = "Which village is this from?";
        whatsAppApiClient.sendText(session.getWhatsappNumber(), msg);
        return msg;
    }

    private String handleVillageStep(WhatsappSession session, IncomingMessage incoming) {
        String village = incoming.text() == null ? "" : incoming.text().trim();
        if (village.isBlank()) {
            String msg = "Please tell me the village name.";
            whatsAppApiClient.sendText(session.getWhatsappNumber(), msg);
            return msg;
        }

        session.setVillage(village);
        session.setStep(ConversationStep.AWAITING_LOCATION);

        String msg = "Last step — please share your location using WhatsApp's location button. "
                + "If you'd rather not, just type your city name instead.";
        whatsAppApiClient.sendText(session.getWhatsappNumber(), msg);
        return msg;
    }

    private String handleLocationStep(AppUser user, WhatsappSession session, IncomingMessage incoming) {
        Double latitude = incoming.latitude();
        Double longitude = incoming.longitude();
        String cityFallback = incoming.text() != null ? incoming.text().trim() : null;

        String resolvedCity = (cityFallback != null && !cityFallback.isBlank())
                ? cityFallback
                : user.getCity();

        if (user.getCity() == null || user.getCity().isBlank()) {
            user.setCity(resolvedCity);
        }
        if (user.getVillage() == null || user.getVillage().isBlank()) {
            user.setVillage(session.getVillage());
        }
        userRepository.save(user);

        Inventory inventory = Inventory.builder()
                .user(user)
                .product(session.getSelectedProduct())
                .quantity(session.getQuantity())
                .unit(session.getUnit())
                .city(resolvedCity)
                .village(session.getVillage())
                .latitude(latitude)
                .longitude(longitude)
                .status("ACTIVE")
                .build();
        inventoryRepository.save(inventory);

        session.resetForNextEntry();

        String msg = "Saved! " + inventory.getQuantity() + " " + inventory.getUnit()
                + " of " + inventory.getProduct().getName()
                + " recorded. Send another product name to add more, or say 'menu' to see the list again.";
        whatsAppApiClient.sendText(user.getWhatsappNumber(), msg);
        return msg;
    }

    // ---- Menu senders --------------------------------------------------

    private String sendLanguageMenu(String phone) {
        String body = "Welcome to Agri Inventory! Please choose your language.";
        whatsAppApiClient.sendList(phone, body, "Choose", "Languages", List.of(
                new String[]{"lang_en", "English"},
                new String[]{"lang_hi", "हिंदी"},
                new String[]{"lang_kn", "ಕನ್ನಡ"}
        ));
        return body;
    }

    private String sendProductMenu(String phone) {
        List<Product> products = productRepository.findByActiveTrue();
        List<String[]> rows = products.stream()
                .limit(9) // leave room for "Other" within WhatsApp's 10-row list limit
                .map(p -> new String[]{"product_" + p.getId(), p.getName()})
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
        rows.add(new String[]{"product_other", "Other"});

        String body = "What have you got today? Choose a product.";
        whatsAppApiClient.sendList(phone, body, "Choose", "Products", rows);
        return body;
    }

    private String capitalize(String value) {
        if (value.isBlank()) return value;
        return Character.toUpperCase(value.charAt(0)) + value.substring(1).toLowerCase();
    }
}
