package com.pratik.agriinventory.dashboard.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pratik.agriinventory.dashboard.dto.CitySummaryResponse;
import com.pratik.agriinventory.dashboard.dto.DashboardSummaryResponse;
import com.pratik.agriinventory.dashboard.dto.ProductSummaryResponse;
import com.pratik.agriinventory.inventory.dto.InventoryResponse;
import com.pratik.agriinventory.inventory.mapper.InventoryMapper;
import com.pratik.agriinventory.inventory.repository.InventoryRepository;
import com.pratik.agriinventory.product.repository.ProductRepository;
import com.pratik.agriinventory.user.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

	private final AppUserRepository userRepository;

	private final ProductRepository productRepository;

	private final InventoryRepository inventoryRepository;

	private final InventoryMapper inventoryMapper;

	public DashboardSummaryResponse getSummary() {

		LocalDate today = LocalDate.now();

		LocalDateTime start = today.atStartOfDay();

		LocalDateTime end = today.plusDays(1).atStartOfDay();

		return DashboardSummaryResponse.builder().totalUsers(userRepository.count())
				.totalProducts(productRepository.count()).totalInventory(inventoryRepository.count())
				.todayEntries(inventoryRepository.countByCreatedAtBetween(start, end)).build();
	}

	@Transactional(readOnly = true)
	public List<InventoryResponse> getRecentInventory() {

		return inventoryRepository.findTop10ByOrderByCreatedAtDesc().stream().map(inventoryMapper::toResponse).toList();

	}

	public List<ProductSummaryResponse> getProductSummary() {

		return inventoryRepository.getProductSummary().stream().map(obj -> new ProductSummaryResponse(

				(String) obj[0],

				(Long) obj[1]))

				.toList();

	}

	public List<CitySummaryResponse> getCitySummary() {

		return inventoryRepository.getCitySummary().stream().map(obj -> new CitySummaryResponse(

				(String) obj[0],

				(Long) obj[1]))

				.toList();

	}

}