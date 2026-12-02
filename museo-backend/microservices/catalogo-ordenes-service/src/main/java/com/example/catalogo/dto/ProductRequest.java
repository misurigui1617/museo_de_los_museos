package com.example.catalogo.dto;

import java.math.BigDecimal;

import com.example.catalogo.model.ProductType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductRequest(
		@NotBlank @Size(max = 200) String name,
		@NotBlank @Size(max = 100) String category,
		@NotNull ProductType type,
		@Size(max = 4000) String description,
		@NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal price,
		@NotNull Boolean isAvailable,
		@NotNull @PositiveOrZero Integer stock,
		@Size(max = 2048) String imageUrl) {
}
