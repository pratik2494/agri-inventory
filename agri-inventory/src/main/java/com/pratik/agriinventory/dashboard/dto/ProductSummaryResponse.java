package com.pratik.agriinventory.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductSummaryResponse {

	private String product;

	private Long count;

}