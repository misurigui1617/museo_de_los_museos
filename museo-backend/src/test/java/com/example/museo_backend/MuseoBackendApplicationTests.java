package com.example.museo_backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;

@SpringBootTest
@AutoConfigureMockMvc
class MuseoBackendApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void postCreatesMuseumAndReturnsOnlyPublicFields() throws Exception {
		String id = "test-" + UUID.randomUUID();
		String requestBody = """
				{
				  "id": "%s",
				  "name": "Museo de Prueba",
				  "country": "Chile",
				  "city": "Valparaíso",
				  "description": "Registro creado desde una prueba de integración.",
				  "classification": "Historia",
				  "virtualTourUrl": "",
				  "imageUrl": "",
				  "imageResId": 0,
				  "latitude": -33.0472,
				  "longitude": -71.6127,
				  "isFavorite": false
				}
				""".formatted(id);

		mockMvc.perform(post("/api/museos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestBody))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not(id)))
				.andExpect(jsonPath("$.imagePath").doesNotExist());

		mockMvc.perform(post("/api/museos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestBody))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not(id)));
	}

	@Test
	void getPutAndDeleteMuseum() throws Exception {
		mockMvc.perform(get("/api/museos/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value("1"));

		mockMvc.perform(put("/api/museos/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Museo actualizado",
								  "country": "Chile",
								  "city": "Santiago",
								  "description": "Descripción actualizada.",
								  "classification": "Arte",
								  "virtualTourUrl": "",
								  "imageUrl": "https://example.com/museo.jpg",
								  "imageResId": 0,
								  "latitude": -33.435,
								  "longitude": -70.660,
								  "isFavorite": false
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Museo actualizado"));

		mockMvc.perform(delete("/api/museos/1"))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/museos/1"))
				.andExpect(status().isNotFound());
	}

	@Test
	void partialPutPreservesOmittedMuseumFieldsAndDoesNotExposeImagePath() throws Exception {
		String createResponse = mockMvc.perform(post("/api/museos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Museo parcial","country":"Chile","city":"Santiago"}
								"""))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		String id = createResponse.replaceAll("(?s).*\"id\":\"([^\"]+)\".*", "$1");

		mockMvc.perform(put("/api/museos/{id}", id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Nombre actualizado"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Nombre actualizado"))
				.andExpect(jsonPath("$.country").value("Chile"))
				.andExpect(jsonPath("$.imagePath").doesNotExist());
	}

	@Test
	void corsPreflightAllowsConfiguredFrontendOrigin() throws Exception {
		mockMvc.perform(options("/api/museos")
						.header("Origin", "http://localhost:3000")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
	}

	@Test
	void corsPreflightRejectsUnconfiguredOrigin() throws Exception {
		mockMvc.perform(options("/api/museos")
						.header("Origin", "https://untrusted.example")
						.header("Access-Control-Request-Method", "POST"))
				.andExpect(status().isForbidden())
				.andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
	}
}
