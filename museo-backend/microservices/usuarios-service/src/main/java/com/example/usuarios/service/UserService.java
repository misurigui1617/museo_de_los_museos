package com.example.usuarios.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.usuarios.exception.ConflictException;
import com.example.usuarios.exception.ResourceNotFoundException;
import com.example.usuarios.dto.UserCreateRequest;
import com.example.usuarios.dto.UserUpdateRequest;
import com.example.usuarios.model.UserAccount;
import com.example.usuarios.model.UserRole;
import com.example.usuarios.repository.UserRepository;

@Service
public class UserService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public List<UserAccount> findAll() {
		return userRepository.findAll();
	}

	public UserAccount findById(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
	}

	public UserAccount create(UserCreateRequest request) {
		if (userRepository.findByEmail(request.email()).isPresent()) {
			throw new ConflictException("El correo ya está registrado");
		}

		UserAccount user = new UserAccount();
		user.setName(request.name());
		user.setEmail(request.email());
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.setRole(UserRole.CLIENT);
		user.setAvatarUrl(request.avatarUrl());
		return save(user);
	}

	public UserAccount update(Long id, UserUpdateRequest request) {
		UserAccount existing = findById(id);
		if (!existing.getEmail().equals(request.email())
				&& userRepository.findByEmail(request.email()).isPresent()) {
			throw new ConflictException("El correo ya está registrado");
		}
		existing.setName(request.name());
		existing.setEmail(request.email());
		if (request.avatarUrl() != null) {
			existing.setAvatarUrl(request.avatarUrl());
		}
		return save(existing);
	}

	public void delete(Long id) {
		findById(id);
		userRepository.deleteById(id);
	}

	private UserAccount save(UserAccount user) {
		try {
			return userRepository.saveAndFlush(user);
		} catch (DataIntegrityViolationException exception) {
			throw new ConflictException("El correo ya está registrado");
		}
	}
}
