package com.pratik.agriinventory.whatsapp.repository;

import com.pratik.agriinventory.whatsapp.entity.WhatsappSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WhatsappSessionRepository extends JpaRepository<WhatsappSession, Long> {
    Optional<WhatsappSession> findByWhatsappNumber(String whatsappNumber);
}
