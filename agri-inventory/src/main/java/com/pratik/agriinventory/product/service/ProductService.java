package com.pratik.agriinventory.product.service;

import com.pratik.agriinventory.exception.DuplicateResourceException;
import com.pratik.agriinventory.exception.ResourceNotFoundException;
import com.pratik.agriinventory.product.dto.ProductRequest;
import com.pratik.agriinventory.product.dto.ProductResponse;
import com.pratik.agriinventory.product.entity.Product;
import com.pratik.agriinventory.product.mapper.ProductMapper;
import com.pratik.agriinventory.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

	private final ProductRepository productRepository;
	private final ProductMapper productMapper;

	public Page<ProductResponse> getAllProducts(int page, int size, String sortBy, String direction) {

		Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

		Pageable pageable = PageRequest.of(page, size, sort);

		return productRepository.findAll(pageable).map(productMapper::toResponse);
	}

	public List<ProductResponse> getActive() {
		return productRepository.findByActiveTrue().stream().map(productMapper::toResponse).toList();
	}

	public ProductResponse getById(Long id) {
		return productMapper.toResponse(findEntityOrThrow(id));
	}

	@Transactional
	public ProductResponse create(ProductRequest request) {
		if (productRepository.existsByNameIgnoreCase(request.name())) {
			throw new DuplicateResourceException("Product already exists: " + request.name());
		}

		Product product = Product.builder().name(request.name()).category(request.category())
				.active(request.active() == null || request.active()).build();

		return productMapper.toResponse(productRepository.save(product));
	}

	@Transactional
	public ProductResponse update(Long id, ProductRequest request) {
		Product product = findEntityOrThrow(id);

		if (!product.getName().equalsIgnoreCase(request.name())
				&& productRepository.existsByNameIgnoreCase(request.name())) {
			throw new DuplicateResourceException("Product already exists: " + request.name());
		}

		product.setName(request.name());
		product.setCategory(request.category());
		if (request.active() != null) {
			product.setActive(request.active());
		}

		return productMapper.toResponse(product);
	}

	@Transactional
	public void delete(Long id) {
		Product product = findEntityOrThrow(id);
		// Soft delete keeps historical inventory entries pointing at a valid product.
		product.setActive(false);
	}

	private Product findEntityOrThrow(Long id) {
		return productRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Product", id));
	}
}
