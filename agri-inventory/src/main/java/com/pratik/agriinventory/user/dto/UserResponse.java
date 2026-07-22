package com.pratik.agriinventory.user.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

	private Long id;

	private String name;

	private String whatsappNumber;

	private String city;

	private String village;

	private String language;

	private LocalDateTime createdAt;

}