package com.pratik.agriinventory.whatsapp.repository;

import com.pratik.agriinventory.whatsapp.entity.ConversationHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationHistoryRepository extends JpaRepository<ConversationHistory, Long> {
}
