package com.pratik.agriinventory.dashboard.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pratik.agriinventory.common.ApiResponse;
import com.pratik.agriinventory.dashboard.dto.CitySummaryResponse;
import com.pratik.agriinventory.dashboard.dto.DashboardSummaryResponse;
import com.pratik.agriinventory.dashboard.dto.ProductSummaryResponse;
import com.pratik.agriinventory.dashboard.service.DashboardService;
import com.pratik.agriinventory.inventory.dto.InventoryResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

	private final DashboardService dashboardService;

	@GetMapping("/summary")
	public ApiResponse<DashboardSummaryResponse> summary() {

		return ApiResponse.success(dashboardService.getSummary());

	}

	@GetMapping("/recent")
	public ApiResponse<List<InventoryResponse>> recent() {

		return ApiResponse.success(dashboardService.getRecentInventory());

	}

	@GetMapping("/product-summary")
	public ApiResponse<List<ProductSummaryResponse>> productSummary() {

		return ApiResponse.success(dashboardService.getProductSummary());

	}

	@GetMapping("/city-summary")
	public ApiResponse<List<CitySummaryResponse>> citySummary() {

		return ApiResponse.success(dashboardService.getCitySummary());

	}
}