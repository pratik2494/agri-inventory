package com.pratik.agriinventory.inventory.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pratik.agriinventory.exception.ResourceNotFoundException;
import com.pratik.agriinventory.inventory.dto.InventoryRequest;
import com.pratik.agriinventory.inventory.dto.InventoryResponse;
import com.pratik.agriinventory.inventory.entity.Inventory;
import com.pratik.agriinventory.inventory.mapper.InventoryMapper;
import com.pratik.agriinventory.inventory.repository.InventoryRepository;
import com.pratik.agriinventory.product.entity.Product;
import com.pratik.agriinventory.product.repository.ProductRepository;
import com.pratik.agriinventory.user.entity.AppUser;
import com.pratik.agriinventory.user.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryService {

	private final InventoryRepository inventoryRepository;
	private final AppUserRepository userRepository;
	private final ProductRepository productRepository;
	private final InventoryMapper inventoryMapper;

	public Page<InventoryResponse> getAll(int page, int size, String sortBy, String direction, String city,
			Long productId, Long userId) {

		Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

		Pageable pageable = PageRequest.of(page, size, sort);

		Page<Inventory> inventories;

		if (city != null && productId != null) {

			inventories = inventoryRepository.findByCityContainingIgnoreCaseAndProductId(city, productId, pageable);

		} else if (city != null) {

			inventories = inventoryRepository.findByCityContainingIgnoreCase(city, pageable);

		} else if (productId != null) {

			inventories = inventoryRepository.findByProductId(productId, pageable);

		} else if (userId != null) {

			inventories = inventoryRepository.findByUserId(userId, pageable);

		} else {

			inventories = inventoryRepository.findAll(pageable);

		}

		return inventories.map(inventoryMapper::toResponse);

	}

	public InventoryResponse getById(Long id) {

		Inventory inventory = inventoryRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Inventory not found"));

		return inventoryMapper.toResponse(inventory);

	}

	public InventoryResponse create(InventoryRequest request) {

		AppUser user = userRepository.findById(request.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		Product product = productRepository.findById(request.getProductId())
				.orElseThrow(() -> new RuntimeException("Product not found"));

		Inventory inventory = Inventory.builder().user(user).product(product).quantity(request.getQuantity())
				.unit(request.getUnit()).city(request.getCity()).village(request.getVillage())
				.latitude(request.getLatitude()).longitude(request.getLongitude()).build();

		return inventoryMapper.toResponse(inventoryRepository.save(inventory));
	}

	public InventoryResponse update(Long id, InventoryRequest request) {

		Inventory inventory = inventoryRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

		AppUser user = userRepository.findById(request.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		Product product = productRepository.findById(request.getProductId())
				.orElseThrow(() -> new ResourceNotFoundException("Product not found"));

		inventory.setUser(user);
		inventory.setProduct(product);
		inventory.setQuantity(request.getQuantity());
		inventory.setUnit(request.getUnit());
		inventory.setCity(request.getCity());
		inventory.setVillage(request.getVillage());
		inventory.setLatitude(request.getLatitude());
		inventory.setLongitude(request.getLongitude());

		return inventoryMapper.toResponse(inventoryRepository.save(inventory));
	}

	public void delete(Long id) {

		Inventory inventory = inventoryRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Inventory not found"));

		inventoryRepository.delete(inventory);

	}

	public List<InventoryResponse> getRecentInventory() {

		return inventoryRepository.findAll().stream().sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
				.limit(10).map(inventoryMapper::toResponse).toList();

	}

}