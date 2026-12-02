package com.example.catalogo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.catalogo.dto.OrderItemRequest;
import com.example.catalogo.dto.OrderItemResponse;
import com.example.catalogo.dto.OrderRequest;
import com.example.catalogo.dto.OrderResponse;
import com.example.catalogo.dto.ProductResponse;
import com.example.catalogo.exception.BadRequestException;
import com.example.catalogo.exception.ConflictException;
import com.example.catalogo.exception.ResourceNotFoundException;
import com.example.catalogo.model.Order;
import com.example.catalogo.model.OrderItem;
import com.example.catalogo.model.OrderStatus;
import com.example.catalogo.model.Product;
import com.example.catalogo.model.ProductType;
import com.example.catalogo.repository.OrderRepository;
import com.example.catalogo.repository.ProductRepository;

@Service
public class OrdenService {
	private static final int LEGACY_DEFAULT_STOCK = 15;

	private final OrderRepository orderRepository;
	private final ProductRepository productRepository;
	private final UserServiceClient userServiceClient;

	public OrdenService(OrderRepository orderRepository, ProductRepository productRepository,
			UserServiceClient userServiceClient) {
		this.orderRepository = orderRepository;
		this.productRepository = productRepository;
		this.userServiceClient = userServiceClient;
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> findAll() {
		return orderRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public OrderResponse findById(Long id) {
		return orderRepository.findById(id)
				.map(this::toResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + id));
	}

	@Transactional
	public OrderResponse create(OrderRequest request) {
		userServiceClient.requireExistingUser(request.userId());

		List<OrderItemRequest> itemsByProductId = request.items().stream()
				.sorted(Comparator.comparing(OrderItemRequest::productId))
				.toList();
		Map<Long, Product> productsById = new HashMap<>();
		for (OrderItemRequest itemRequest : itemsByProductId) {
			Product product = productRepository.findByIdForUpdate(itemRequest.productId())
					.orElseThrow(() -> new ResourceNotFoundException(
							"Producto no encontrado: " + itemRequest.productId()));
			productsById.put(itemRequest.productId(), product);
		}

		Order order = new Order();
		order.setUserId(request.userId());
		order.setStatus(OrderStatus.PENDING.name());
		order.setShippingAddress(request.shippingAddress().trim());
		order.setInternational(request.isInternational());
		order.setCreatedAt(LocalDateTime.now());

		BigDecimal subtotal = BigDecimal.ZERO;
		int totalQuantity = 0;
		List<OrderItem> orderItems = new ArrayList<>();
		for (OrderItemRequest itemRequest : request.items()) {
			Product product = productsById.get(itemRequest.productId());
			int stock = product.getStock() == null ? LEGACY_DEFAULT_STOCK : product.getStock();
			boolean available = product.getIsAvailable() == null || product.getIsAvailable();
			if (!available) {
				throw new ConflictException("El producto no está disponible: " + product.getId());
			}
			if (itemRequest.quantity() > stock) {
				throw new ConflictException("Stock insuficiente para el producto: " + product.getId());
			}
			if (!Double.isFinite(product.getPrice()) || product.getPrice() < 0) {
				throw new BadRequestException(
						"El precio del producto debe ser un monto válido no negativo");
			}

			BigDecimal unitPrice = BigDecimal.valueOf(product.getPrice())
					.setScale(2, RoundingMode.HALF_UP);
			subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity())));
			try {
				totalQuantity = Math.addExact(totalQuantity, itemRequest.quantity());
			} catch (ArithmeticException exception) {
				throw new BadRequestException("La cantidad total de productos supera el límite permitido");
			}

			OrderItem orderItem = snapshot(product, itemRequest.quantity(), unitPrice);
			orderItem.setOrder(order);
			orderItems.add(orderItem);

			product.setStock(stock - itemRequest.quantity());
			productRepository.save(product);
		}

		BigDecimal shippingCost = calculateShipping(request.isInternational(), totalQuantity);
		BigDecimal total = subtotal.add(shippingCost).setScale(2, RoundingMode.HALF_UP);
		order.setProductId(orderItems.get(0).getProductId());
		order.setQuantity(totalQuantity);
		order.setSubtotal(subtotal.doubleValue());
		order.setShippingCost(shippingCost.doubleValue());
		order.setTotal(total.doubleValue());
		order.setItems(orderItems);
		return toResponse(orderRepository.save(order));
	}

	@Transactional
	public OrderResponse updateStatus(Long id, OrderStatus status) {
		Order order = orderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + id));
		order.setStatus(status.name());
		return toResponse(orderRepository.save(order));
	}

	@Transactional
	public void delete(Long id) {
		Order order = orderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + id));
		for (OrderItem item : order.getItems().stream()
				.sorted(Comparator.comparing(OrderItem::getProductId))
				.toList()) {
			Product product = productRepository.findByIdForUpdate(item.getProductId()).orElse(null);
			if (product == null) {
				continue;
			}
			int stock = product.getStock() == null ? LEGACY_DEFAULT_STOCK : product.getStock();
			try {
				product.setStock(Math.addExact(stock, item.getQuantity()));
			} catch (ArithmeticException exception) {
				throw new ConflictException(
						"No se puede restaurar el stock del producto: " + product.getId());
			}
			if (item.isAvailable() && stock == 0) {
				product.setAvailable(true);
			}
			productRepository.save(product);
		}
		orderRepository.delete(order);
	}

	private BigDecimal calculateShipping(boolean international, int itemCount) {
		BigDecimal base = BigDecimal.valueOf(international ? 25000 : 5000);
		BigDecimal perItem = BigDecimal.valueOf(international ? 3000 : 1000);
		return base.add(perItem.multiply(BigDecimal.valueOf(itemCount)))
				.setScale(2, RoundingMode.HALF_UP);
	}

	private OrderItem snapshot(Product product, int quantity, BigDecimal unitPrice) {
		OrderItem item = new OrderItem();
		item.setProductId(product.getId());
		item.setProductName(product.getName());
		item.setCategory(product.getCategory() == null ? "General" : product.getCategory());
		item.setType(product.getType() == null ? ProductType.PRODUCT : product.getType());
		item.setDescription(product.getDescription() == null ? "" : product.getDescription());
		item.setUnitPrice(unitPrice.doubleValue());
		item.setQuantity(quantity);
		item.setAvailable(product.getIsAvailable() == null || product.getIsAvailable());
		item.setStock(product.getStock() == null ? LEGACY_DEFAULT_STOCK : product.getStock());
		item.setImageUrl(product.getImageUrl() == null ? "" : product.getImageUrl());
		return item;
	}

	private OrderResponse toResponse(Order order) {
		List<OrderItemResponse> items = order.getItems().stream()
				.map(item -> new OrderItemResponse(
						new ProductResponse(
								item.getProductId(),
								item.getProductName(),
								item.getCategory(),
								item.getType(),
								item.getDescription(),
								BigDecimal.valueOf(item.getUnitPrice()).setScale(2, RoundingMode.HALF_UP),
								item.isAvailable(),
								item.getStock(),
								item.getImageUrl()),
						item.getQuantity()))
				.toList();
		BigDecimal total = BigDecimal.valueOf(order.getTotal()).setScale(2, RoundingMode.HALF_UP);
		BigDecimal subtotal = BigDecimal.valueOf(order.getSubtotal() == null ? 0.0 : order.getSubtotal())
				.setScale(2, RoundingMode.HALF_UP);
		BigDecimal shippingCost = BigDecimal.valueOf(
				order.getShippingCost() == null ? 0.0 : order.getShippingCost())
				.setScale(2, RoundingMode.HALF_UP);
		String date = order.getCreatedAt() == null
				? ""
				: order.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE);
		return new OrderResponse(order.getId(), order.getProductId(), order.getUserId(),
				order.getQuantity(), order.getStatus(), total, items, subtotal,
				shippingCost, Boolean.TRUE.equals(order.isInternational()),
				order.getShippingAddress(), date);
	}
}
