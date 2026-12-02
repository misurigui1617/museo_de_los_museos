package com.example.catalogo.dto;

public record OrderItemResponse(
		ProductResponse productCourse,
		int quantity) {
}
