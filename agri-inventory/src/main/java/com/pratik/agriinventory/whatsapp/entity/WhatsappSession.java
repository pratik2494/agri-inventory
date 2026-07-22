package com.pratik.agriinventory.whatsapp.entity;

import com.pratik.agriinventory.product.entity.Product;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "whatsapp_session")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsappSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "whatsapp_number", nullable = false, unique = true, length = 20)
    private String whatsappNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    @Builder.Default
    private ConversationStep step = ConversationStep.AWAITING_LANGUAGE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_product_id")
    private Product selectedProduct;

    @Column(name = "pending_product_name", length = 150)
    private String pendingProductName;

    private BigDecimal quantity;

    private String unit;

    private String village;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void onSave() {
        updatedAt = LocalDateTime.now();
    }

    /** Reset back to the start of a fresh inventory entry, keeping the phone number. */
    public void resetForNextEntry() {
        this.step = ConversationStep.AWAITING_PRODUCT;
        this.selectedProduct = null;
        this.pendingProductName = null;
        this.quantity = null;
        this.unit = null;
        this.village = null;
    }
}
