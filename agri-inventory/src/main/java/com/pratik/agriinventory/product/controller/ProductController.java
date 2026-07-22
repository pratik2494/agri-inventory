package com.pratik.agriinventory.product.controller;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pratik.agriinventory.common.ApiResponse;
import com.pratik.agriinventory.product.dto.ProductRequest;
import com.pratik.agriinventory.product.dto.ProductResponse;
import com.pratik.agriinventory.product.service.ProductService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Manage the agricultural product catalog")
public class ProductController {

	private final ProductService productService;

	@GetMapping
	public ApiResponse<Page<ProductResponse>> getAll(

			@RequestParam(defaultValue = "0") int page,

			@RequestParam(defaultValue = "10") int size,

			@RequestParam(defaultValue = "createdAt") String sortBy,

			@RequestParam(defaultValue = "desc") String direction) {

		return ApiResponse.success(productService.getAllProducts(page, size, sortBy, direction));
	}

	@GetMapping("/{id}")
	public ApiResponse<ProductResponse> getById(@PathVariable Long id) {
		return ApiResponse.success(productService.getById(id));
	}

	@PostMapping
	public ApiResponse<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
		return ApiResponse.success("Product created", productService.create(request));
	}

	@PutMapping("/{id}")
	public ApiResponse<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
		return ApiResponse.success("Product updated", productService.update(id, request));
	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable Long id) {
		productService.delete(id);
		return ApiResponse.success("Product deactivated", null);
	}
}
