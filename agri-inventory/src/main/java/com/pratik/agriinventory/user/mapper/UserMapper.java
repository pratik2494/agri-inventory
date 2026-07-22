package com.pratik.agriinventory.user.mapper;

import org.springframework.stereotype.Component;

import com.pratik.agriinventory.user.dto.UserRequest;
import com.pratik.agriinventory.user.dto.UserResponse;
import com.pratik.agriinventory.user.entity.AppUser;

@Component
public class UserMapper {

	public AppUser toEntity(UserRequest request) {

		return AppUser.builder().name(request.getName()).whatsappNumber(request.getWhatsappNumber())
				.city(request.getCity()).village(request.getVillage())
				.language(request.getLanguage() == null ? "en" : request.getLanguage()).build();

	}

	public UserResponse toResponse(AppUser user) {

		return UserResponse.builder().id(user.getId()).name(user.getName()).whatsappNumber(user.getWhatsappNumber())
				.city(user.getCity()).village(user.getVillage()).language(user.getLanguage())
				.createdAt(user.getCreatedAt()).build();

	}

}