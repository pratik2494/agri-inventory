package com.pratik.agriinventory.user.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pratik.agriinventory.exception.ResourceNotFoundException;
import com.pratik.agriinventory.user.dto.UserRequest;
import com.pratik.agriinventory.user.dto.UserResponse;
import com.pratik.agriinventory.user.entity.AppUser;
import com.pratik.agriinventory.user.mapper.UserMapper;
import com.pratik.agriinventory.user.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

	private final AppUserRepository userRepository;
	private final UserMapper userMapper;

	public Page<UserResponse> getAllUsers(int page, int size, String sortBy, String direction) {

		Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

		Pageable pageable = PageRequest.of(page, size, sort);

		return userRepository.findAll(pageable).map(userMapper::toResponse);
	}

	public UserResponse getUser(Long id) {

		AppUser user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

		return userMapper.toResponse(user);

	}

	public UserResponse create(UserRequest request) {

		if (userRepository.existsByWhatsappNumber(request.getWhatsappNumber())) {
			throw new ResourceNotFoundException("Whatsapp number already exists");
		}

		AppUser user = userMapper.toEntity(request);

		return userMapper.toResponse(userRepository.save(user));

	}

	public UserResponse update(Long id, UserRequest request) {

		AppUser user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

		user.setName(request.getName());
		user.setWhatsappNumber(request.getWhatsappNumber());
		user.setCity(request.getCity());
		user.setVillage(request.getVillage());
		user.setLanguage(request.getLanguage());

		return userMapper.toResponse(userRepository.save(user));

	}

	public void delete(Long id) {

		AppUser user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

		userRepository.delete(user);

	}

}