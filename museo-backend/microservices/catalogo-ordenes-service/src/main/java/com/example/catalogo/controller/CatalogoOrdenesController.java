package com.example.catalogo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.catalogo.dto.OrderRequest;
import com.example.catalogo.dto.OrderResponse;
import com.example.catalogo.dto.ProductRequest;
import com.example.catalogo.dto.ProductResponse;
import com.example.catalogo.model.OrderStatus;
import com.example.catalogo.service.CatalogoService;
import com.example.catalogo.service.OrdenService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CatalogoOrdenesController {
	private final CatalogoService catalogoService;
	private final OrdenService ordenService;

	public CatalogoOrdenesController(CatalogoService catalogoService, OrdenService ordenService) {
		this.catalogoService = catalogoService;
		this.ordenService = ordenService;
	}

	@GetMapping("/productos")
	public List<ProductResponse> obtenerProductos() {
		return catalogoService.findAll();
	}

	@GetMapping("/productos/{id}")
	public ProductResponse obtenerProducto(@PathVariable Long id) {
		return catalogoService.findById(id);
	}

	@PostMapping("/productos")
	public ResponseEntity<ProductResponse> crearProducto(
			@Valid @RequestBody ProductRequest request) {
		return ResponseEntity.status(201).body(catalogoService.create(request));
	}

	@PutMapping("/productos/{id}")
	public ProductResponse actualizarProducto(@PathVariable Long id,
			@Valid @RequestBody ProductRequest request) {
		return catalogoService.update(id, request);
	}

	@DeleteMapping("/productos/{id}")
	public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
		catalogoService.delete(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/ordenes")
	public List<OrderResponse> obtenerOrdenes() {
		return ordenService.findAll();
	}

	@GetMapping("/ordenes/{id}")
	public OrderResponse obtenerOrden(@PathVariable Long id) {
		return ordenService.findById(id);
	}

	@PostMapping("/ordenes")
	public ResponseEntity<OrderResponse> crearOrden(@Valid @RequestBody OrderRequest order) {
		return ResponseEntity.status(201).body(ordenService.create(order));
	}

	@DeleteMapping("/ordenes/{id}")
	public ResponseEntity<Void> eliminarOrden(@PathVariable Long id) {
		ordenService.delete(id);
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/ordenes/{id}/estado")
	public OrderResponse actualizarEstadoOrden(@PathVariable Long id,
			@RequestParam OrderStatus status) {
		return ordenService.updateStatus(id, status);
	}
}
