package com.example.catalogo.dto;

import java.math.BigDecimal;

import com.example.catalogo.model.ProductType;

public record ProductResponse(
		Long id,
		String name,
		String category,
		ProductType type,
		String description,
		BigDecimal price,
		boolean isAvailable,
		int stock,
		String imageUrl) {
}
