package com.example.catalogo.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderRequest(
		@NotNull @Positive Long userId,
		@NotEmpty List<@Valid OrderItemRequest> items,
		@NotBlank @Size(max = 2000) String shippingAddress,
		@NotNull Boolean isInternational) {
}
