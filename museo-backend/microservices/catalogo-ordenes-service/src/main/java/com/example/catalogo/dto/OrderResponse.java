package com.example.catalogo.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(
		Long id,
		Long productId,
		Long userId,
		int quantity,
		String status,
		BigDecimal total,
		List<OrderItemResponse> items,
		BigDecimal subtotal,
		BigDecimal shippingCost,
		boolean isInternational,
		String shippingAddress,
		String date) {
}
