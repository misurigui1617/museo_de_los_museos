package com.example.usuarios.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.usuarios.dto.UserCreateRequest;
import com.example.usuarios.dto.UserResponse;
import com.example.usuarios.dto.UserUpdateRequest;
import com.example.usuarios.model.UserAccount;
import com.example.usuarios.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UserController {
	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	public List<UserResponse> obtenerUsuarios() {
		return userService.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@GetMapping("/{id}")
	public UserResponse obtenerUsuario(@PathVariable Long id) {
		return toResponse(userService.findById(id));
	}

	@PostMapping
	public ResponseEntity<UserResponse> crearUsuario(
			@Valid @RequestBody UserCreateRequest request) {
		return ResponseEntity.status(201).body(toResponse(userService.create(request)));
	}

	@PutMapping("/{id}")
	public UserResponse actualizarUsuario(@PathVariable Long id,
			@Valid @RequestBody UserUpdateRequest request) {
		return toResponse(userService.update(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
		userService.delete(id);
		return ResponseEntity.noContent().build();
	}

	private UserResponse toResponse(UserAccount user) {
		return new UserResponse(user.getId(), user.getName(), user.getEmail(),
				user.getRole() == null ? "CLIENT" : user.getRole().name(),
				user.getAvatarUrl());
	}
}
