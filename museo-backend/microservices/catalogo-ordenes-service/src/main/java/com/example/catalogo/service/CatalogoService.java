package com.example.catalogo.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.catalogo.dto.ProductRequest;
import com.example.catalogo.dto.ProductResponse;
import com.example.catalogo.exception.BadRequestException;
import com.example.catalogo.exception.ResourceNotFoundException;
import com.example.catalogo.model.Product;
import com.example.catalogo.model.ProductType;
import com.example.catalogo.repository.ProductRepository;

@Service
public class CatalogoService {
	private final ProductRepository productRepository;

	public CatalogoService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public List<ProductResponse> findAll() {
		return productRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	public ProductResponse findById(Long id) {
		return productRepository.findById(id)
				.map(this::toResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
	}

	public ProductResponse create(ProductRequest request) {
		Product product = new Product();
		apply(request, product);
		return toResponse(productRepository.save(product));
	}

	public ProductResponse update(Long id, ProductRequest request) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
		apply(request, product);
		return toResponse(productRepository.save(product));
	}

	public void delete(Long id) {
		findById(id);
		productRepository.deleteById(id);
	}

	private void apply(ProductRequest request, Product product) {
		product.setName(request.name());
		product.setCategory(request.category());
		product.setType(request.type());
		product.setDescription(request.description());
		double price = request.price().doubleValue();
		if (!Double.isFinite(price)) {
			throw new BadRequestException("El precio excede el rango permitido");
		}
		product.setPrice(price);
		product.setAvailable(request.isAvailable());
		product.setStock(request.stock());
		product.setImageUrl(request.imageUrl());
	}

	private ProductResponse toResponse(Product product) {
		String category = product.getCategory() == null ? "General" : product.getCategory();
		ProductType type = product.getType() == null ? ProductType.PRODUCT : product.getType();
		boolean available = product.getIsAvailable() == null || product.getIsAvailable();
		int stock = product.getStock() == null ? 15 : product.getStock();
		return new ProductResponse(product.getId(), product.getName(), category,
				type, product.getDescription() == null ? "" : product.getDescription(),
				BigDecimal.valueOf(product.getPrice()), available, stock,
				product.getImageUrl() == null ? "" : product.getImageUrl());
	}
}
