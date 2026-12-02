package com.example.museo_backend.controller;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.museo_backend.model.Museum;
import com.example.museo_backend.dto.MuseumCreateRequest;
import com.example.museo_backend.dto.MuseumResponse;
import com.example.museo_backend.dto.MuseumUpdateRequest;
import com.example.museo_backend.service.MuseumService;
import com.example.museo_backend.storage.LocalImageStorageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/museos")
public class MuseumController {

	private final MuseumService museumService;
	private final LocalImageStorageService imageStorageService;

	public MuseumController(MuseumService museumService,
			LocalImageStorageService imageStorageService) {
		this.museumService = museumService;
		this.imageStorageService = imageStorageService;
	}

	@GetMapping
	public List<MuseumResponse> obtenerMuseos() {
		return museumService.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@GetMapping("/{id}")
	public ResponseEntity<MuseumResponse> obtenerMuseo(@PathVariable String id) {
		return ResponseEntity.ok(toResponse(museumService.findById(id)));
	}

	@PostMapping
	public ResponseEntity<MuseumResponse> crearMuseo(
			@Valid @RequestBody MuseumCreateRequest request) {
		Museum museum = new Museum();
		museum.setName(request.name().trim());
		museum.setCountry(request.country());
		museum.setCity(request.city());
		museum.setDescription(request.description());
		museum.setClassification(request.classification());
		museum.setVirtualTourUrl(request.virtualTourUrl());
		museum.setImageUrl(request.imageUrl());
		museum.setImageResId(request.imageResId());
		museum.setLatitude(request.latitude() == null ? 0.0 : request.latitude());
		museum.setLongitude(request.longitude() == null ? 0.0 : request.longitude());
		museum.setIsFavorite(Boolean.TRUE.equals(request.isFavorite()));
		return ResponseEntity.status(201).body(toResponse(museumService.create(museum)));
	}

	@PutMapping("/{id}")
	public ResponseEntity<MuseumResponse> actualizarMuseo(@PathVariable String id,
			@Valid @RequestBody MuseumUpdateRequest request) {
		return ResponseEntity.ok(toResponse(museumService.update(id, request)));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminarMuseo(@PathVariable String id) {
		museumService.delete(id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<MuseumResponse> subirImagen(@PathVariable String id,
			@RequestParam("file") MultipartFile file) throws IOException {
		Museum museum = museumService.findById(id);
		String fileName = imageStorageService.store(file);
		museum.setImagePath(fileName);
		museum.setImageUrl(null);
		return ResponseEntity.ok(toResponse(museumService.saveUploadedImage(museum)));
	}

	@GetMapping("/{id}/imagen")
	public ResponseEntity<UrlResource> obtenerImagen(@PathVariable String id)
			throws MalformedURLException {
		Museum museum = museumService.findById(id);
		UrlResource resource = imageStorageService.load(museum);
		String contentType = imageStorageService.detectContentType(resource);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(contentType))
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=\"" +
								resource.getFilename().replace("\"", "") + "\"")
				.body(resource);
	}

	private MuseumResponse toResponse(Museum museum) {
		return new MuseumResponse(museum.getId(), museum.getName(), museum.getCountry(),
				museum.getCity(), museum.getDescription(), museum.getClassification(),
				museum.getVirtualTourUrl(), museum.getImageUrl(), museum.getImageResId(),
				museum.getLatitude(), museum.getLongitude(), museum.getIsFavorite());
	}
}
