package com.example.usuarios.dto;

public record UserResponse(
		Long id,
		String name,
		String email,
		String role,
		String avatarUrl) {
}
