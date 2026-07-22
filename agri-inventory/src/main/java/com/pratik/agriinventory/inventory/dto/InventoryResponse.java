package com.pratik.agriinventory.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InventoryResponse {

	private Long id;
	private Long userId;
	private String farmerName;
	private String whatsappNumber;
	private Long productId;
	private String productName;
	private BigDecimal quantity;
	private String unit;
	private String city;
	private String village;
	private Double latitude;
	private Double longitude;
	private String status;
	private LocalDateTime createdAt;
}