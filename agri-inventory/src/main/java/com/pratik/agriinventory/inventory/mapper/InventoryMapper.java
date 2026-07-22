package com.pratik.agriinventory.inventory.mapper;

import org.springframework.stereotype.Component;

import com.pratik.agriinventory.inventory.dto.InventoryResponse;
import com.pratik.agriinventory.inventory.entity.Inventory;

@Component
public class InventoryMapper {

	public InventoryResponse toResponse(Inventory inventory) {
		return InventoryResponse.builder().id(inventory.getId()).userId(inventory.getUser().getId())
				.farmerName(inventory.getUser().getName()).whatsappNumber(inventory.getUser().getWhatsappNumber())
				.productId(inventory.getProduct().getId()).productName(inventory.getProduct().getName())
				.quantity(inventory.getQuantity()).unit(inventory.getUnit()).city(inventory.getCity())
				.village(inventory.getVillage()).latitude(inventory.getLatitude()).longitude(inventory.getLongitude())
				.status(inventory.getStatus()).createdAt(inventory.getCreatedAt()).build();
	}

}