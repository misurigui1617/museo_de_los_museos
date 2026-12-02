package com.example.museo_backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.museo_backend.exception.ConflictException;
import com.example.museo_backend.exception.ResourceNotFoundException;
import com.example.museo_backend.dto.MuseumUpdateRequest;
import com.example.museo_backend.model.Museum;
import com.example.museo_backend.repository.MuseumRepository;

@Service
public class MuseumService {

	private final MuseumRepository museumRepository;

	public MuseumService(MuseumRepository museumRepository) {
		this.museumRepository = museumRepository;
	}

	public List<Museum> findAll() {
		return museumRepository.findAll();
	}

	public Museum findById(String id) {
		return museumRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Museo no encontrado: " + id));
	}

	@Transactional
	public Museum create(Museum museum) {
		if (museum.getId() == null || museum.getId().isBlank()) {
			museum.setId(UUID.randomUUID().toString());
		} else if (museumRepository.existsById(museum.getId())) {
			throw new ConflictException("Ya existe el museo con id: " + museum.getId());
		}
		museum.setImageResId(0);
		return museumRepository.save(museum);
	}

	@Transactional
	public Museum update(String id, MuseumUpdateRequest request) {
		Museum existing = findById(id);
		if (request.name() != null) {
			existing.setName(request.name().trim());
		}
		if (request.country() != null) {
			existing.setCountry(request.country());
		}
		if (request.city() != null) {
			existing.setCity(request.city());
		}
		if (request.description() != null) {
			existing.setDescription(request.description());
		}
		if (request.classification() != null) {
			existing.setClassification(request.classification());
		}
		if (request.virtualTourUrl() != null) {
			existing.setVirtualTourUrl(request.virtualTourUrl());
		}
		if (request.imageUrl() != null) {
			existing.setImageUrl(request.imageUrl());
		}
		if (request.imageResId() != null) {
			existing.setImageResId(request.imageResId());
		}
		if (request.latitude() != null) {
			existing.setLatitude(request.latitude());
		}
		if (request.longitude() != null) {
			existing.setLongitude(request.longitude());
		}
		if (request.isFavorite() != null) {
			existing.setIsFavorite(request.isFavorite());
		}
		return museumRepository.save(existing);
	}

	@Transactional
	public void delete(String id) {
		if (!museumRepository.existsById(id)) {
			throw new ResourceNotFoundException("Museo no encontrado: " + id);
		}
		museumRepository.deleteById(id);
	}

	public Museum saveUploadedImage(Museum museum) {
		return museumRepository.save(museum);
	}
}
