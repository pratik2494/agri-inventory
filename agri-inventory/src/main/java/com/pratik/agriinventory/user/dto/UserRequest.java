package com.pratik.agriinventory.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserRequest {

	@NotBlank(message = "Name is required")
	private String name;

	@NotBlank(message = "Whatsapp Number is required")
	@Pattern(regexp = "^[6-9][0-9]{9}$", message = "Invalid mobile number")
	private String whatsappNumber;

	@NotBlank(message = "City is required")
	private String city;

	private String village;

	private String language;

}