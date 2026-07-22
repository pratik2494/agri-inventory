package com.pratik.agriinventory.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {

	private long totalUsers;

	private long totalProducts;

	private long totalInventory;

	private long todayEntries;

}