package com.example.catalogo.service;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.catalogo.exception.ResourceNotFoundException;
import com.example.catalogo.exception.ServiceUnavailableException;

@Service
public class UserServiceClient {
	private final RestClient restClient;

	public UserServiceClient(RestClient.Builder builder,
			@Value("${usuarios.service.url:http://localhost:8082}") String serviceUrl) {
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
				HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build());
		requestFactory.setReadTimeout(Duration.ofSeconds(2));
		this.restClient = builder.baseUrl(serviceUrl)
				.requestFactory(requestFactory)
				.build();
	}

	public void requireExistingUser(Long userId) {
		try {
			restClient.get()
					.uri("/api/usuarios/{id}", userId)
					.retrieve()
					.toBodilessEntity();
		} catch (HttpClientErrorException.NotFound exception) {
			throw new ResourceNotFoundException("Usuario no encontrado: " + userId);
		} catch (RestClientException exception) {
			throw new ServiceUnavailableException(
					"No se pudo validar el usuario; el servicio de usuarios no está disponible",
					exception);
		}
	}
}
