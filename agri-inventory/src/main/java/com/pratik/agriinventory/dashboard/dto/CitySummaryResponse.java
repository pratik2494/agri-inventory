package com.pratik.agriinventory.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CitySummaryResponse {

	private String city;

	private Long count;

}