package com.pratik.agriinventory.user.controller;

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
import com.pratik.agriinventory.user.dto.UserRequest;
import com.pratik.agriinventory.user.dto.UserResponse;
import com.pratik.agriinventory.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Validated
public class UserController {

	private final UserService userService;

	@GetMapping
	public ApiResponse<Page<UserResponse>> getAll(

			@RequestParam(defaultValue = "0") int page,

			@RequestParam(defaultValue = "10") int size,

			@RequestParam(defaultValue = "createdAt") String sortBy,

			@RequestParam(defaultValue = "desc") String direction) {

		return ApiResponse.success(userService.getAllUsers(page, size, sortBy, direction));
	}

	@GetMapping("/{id}")
	public ApiResponse<UserResponse> getById(@PathVariable Long id) {

		return ApiResponse.success(userService.getUser(id));

	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ApiResponse<UserResponse> create(@Valid @RequestBody UserRequest request) {

		return ApiResponse.success(userService.create(request));

	}

	@PutMapping("/{id}")
	public ApiResponse<UserResponse> update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {

		return ApiResponse.success(userService.update(id, request));

	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable Long id) {

		userService.delete(id);

		return ApiResponse.success(null);

	}

}