package com.pratik.agriinventory.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductRequest(
		@NotBlank(message = "Product name is required") @Size(max = 150, message = "Product name must be at most 150 characters") String name,

		@Size(max = 100, message = "Category must be at most 100 characters") String category,

		Boolean active) {
}
