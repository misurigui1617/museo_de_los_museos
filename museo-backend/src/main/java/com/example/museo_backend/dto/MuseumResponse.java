package com.example.museo_backend.dto;

public record MuseumResponse(
		String id,
		String name,
		String country,
		String city,
		String description,
		String classification,
		String virtualTourUrl,
		String imageUrl,
		Integer imageResId,
		double latitude,
		double longitude,
		boolean isFavorite) {
}
