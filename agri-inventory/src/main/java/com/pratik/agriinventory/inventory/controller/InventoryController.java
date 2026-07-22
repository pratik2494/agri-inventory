package com.pratik.agriinventory.inventory.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pratik.agriinventory.common.ApiResponse;
import com.pratik.agriinventory.inventory.dto.InventoryRequest;
import com.pratik.agriinventory.inventory.dto.InventoryResponse;
import com.pratik.agriinventory.inventory.service.InventoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Validated
public class InventoryController {

	private final InventoryService inventoryService;

	@GetMapping
	public ApiResponse<Page<InventoryResponse>> getAll(

			@RequestParam(defaultValue = "0") int page,

			@RequestParam(defaultValue = "10") int size,

			@RequestParam(defaultValue = "createdAt") String sortBy,

			@RequestParam(defaultValue = "desc") String direction,

			@RequestParam(required = false) String city,

			@RequestParam(required = false) Long productId,

			@RequestParam(required = false) Long userId) {

		return ApiResponse.success(

				inventoryService.getAll(page, size, sortBy, direction, city, productId, userId));

	}

	@GetMapping("/{id}")
	public ApiResponse<InventoryResponse> getById(@PathVariable Long id) {

		return ApiResponse.success(inventoryService.getById(id));

	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ApiResponse<InventoryResponse> create(@Valid @RequestBody InventoryRequest request) {

		return ApiResponse.success(inventoryService.create(request));

	}

	@PutMapping("/{id}")
	public ApiResponse<InventoryResponse> update(@PathVariable Long id, @Valid @RequestBody InventoryRequest request) {

		return ApiResponse.success(inventoryService.update(id, request));

	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable Long id) {

		inventoryService.delete(id);

		return ApiResponse.success(null);

	}

	@GetMapping("/recent")
	public ApiResponse<List<InventoryResponse>> recent() {

		return ApiResponse.success(inventoryService.getRecentInventory());

	}

}