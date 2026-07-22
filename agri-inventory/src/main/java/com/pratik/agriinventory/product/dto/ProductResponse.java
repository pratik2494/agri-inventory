package com.pratik.agriinventory.product.dto;

import java.time.LocalDateTime;

public record ProductResponse(Long id, String name, String category, boolean active, LocalDateTime createdAt,
		LocalDateTime updatedAt) {
}
