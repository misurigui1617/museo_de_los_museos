package com.example.museo_backend.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.museo_backend.exception.ConflictException;
import com.example.museo_backend.model.Museum;

@Service
public class LocalImageStorageService {

	private final Path uploadDirectory;

	public LocalImageStorageService(@Value("${app.upload-directory:uploads}") String uploadDirectory)
			throws IOException {
		this.uploadDirectory = Paths.get(uploadDirectory).toAbsolutePath().normalize();
		Files.createDirectories(this.uploadDirectory);
	}

	public String store(MultipartFile file) throws IOException {
		String contentType = file.getContentType();
		if (file.isEmpty() || contentType == null ||
				!contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
			throw new ConflictException("El archivo debe ser una imagen");
		}

		String originalName = file.getOriginalFilename();
		String extension = "";
		if (originalName != null) {
			int separator = Math.max(originalName.lastIndexOf('/'), originalName.lastIndexOf('\\'));
			originalName = originalName.substring(separator + 1);
			int dot = originalName.lastIndexOf('.');
			if (dot >= 0) {
				extension = originalName.substring(dot).toLowerCase(Locale.ROOT);
			}
		}

		String fileName = UUID.randomUUID() + extension;
		Files.copy(file.getInputStream(),
				uploadDirectory.resolve(fileName),
				StandardCopyOption.REPLACE_EXISTING);
		return fileName;
	}

	public UrlResource load(Museum museum) {
		if (museum.getImagePath() == null || museum.getImagePath().isBlank()) {
			throw new ConflictException("El museo no tiene una imagen local");
		}
		try {
			Path file = uploadDirectory.resolve(museum.getImagePath()).normalize();
			if (!file.startsWith(uploadDirectory) || !Files.exists(file)) {
				throw new ConflictException("La imagen no existe");
			}
			return new UrlResource(file.toUri());
		} catch (Exception exception) {
			throw new ConflictException("No fue posible cargar la imagen");
		}
	}

	public String detectContentType(UrlResource resource) {
		try {
			String contentType = Files.probeContentType(resource.getFile().toPath());
			return contentType == null ? "application/octet-stream" : contentType;
		} catch (IOException exception) {
			return "application/octet-stream";
		}
	}
}
