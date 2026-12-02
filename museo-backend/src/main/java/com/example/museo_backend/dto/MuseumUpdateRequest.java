package com.example.museo_backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MuseumUpdateRequest(
		@Size(max = 200) @Pattern(regexp = ".*\\S.*") String name,
		@Size(max = 120) String country,
		@Size(max = 120) String city,
		@Size(max = 4000) String description,
		@Size(max = 120) String classification,
		@Size(max = 2048) String virtualTourUrl,
		@Size(max = 2048) String imageUrl,
		Integer imageResId,
		@DecimalMin("-90.0") @DecimalMax("90.0")
		Double latitude,
		@DecimalMin("-180.0") @DecimalMax("180.0")
		Double longitude,
		Boolean isFavorite) {
}
