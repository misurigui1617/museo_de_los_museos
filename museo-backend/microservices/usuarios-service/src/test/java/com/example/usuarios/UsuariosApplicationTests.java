package com.example.usuarios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.example.usuarios.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
class UsuariosApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void setUp() {
		userRepository.deleteAll();
	}

	@Test
	void createsUserAndReturnsConflictForDuplicateEmail() throws Exception {
		String request = """
				{"name":"Usuario de prueba","email":"prueba@example.com","password":"secreto123","role":"ADMIN","avatarUrl":"https://example.com/avatar.png"}
				""";

		mockMvc.perform(post("/api/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content(request))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.role").value("CLIENT"))
				.andExpect(jsonPath("$.avatarUrl").value("https://example.com/avatar.png"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());

		var savedUser = userRepository.findByEmail("prueba@example.com").orElseThrow();
		org.junit.jupiter.api.Assertions.assertTrue(
				passwordEncoder.matches("secreto123", savedUser.getPasswordHash()));

		mockMvc.perform(post("/api/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content(request))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.error").value("Conflict"));
	}

	@Test
	void rejectsInvalidUserAndReturnsNotFoundForMissingUser() throws Exception {
		mockMvc.perform(post("/api/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Usuario de prueba","email":"no-es-email","password":"secreto123"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));

		mockMvc.perform(get("/api/usuarios/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Not Found"));
	}

	@Test
	void updatesUserUsingNameAndEmailRequest() throws Exception {
		mockMvc.perform(post("/api/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Usuario de prueba","email":"prueba@example.com","password":"secreto123"}
								"""))
				.andExpect(status().isCreated());

		Long userId = userRepository.findByEmail("prueba@example.com")
				.orElseThrow()
				.getId();

		mockMvc.perform(put("/api/usuarios/{id}", userId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"javier","email":"javier@ivan.com"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("javier"))
				.andExpect(jsonPath("$.email").value("javier@ivan.com"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());
	}

	@Test
	void corsPreflightAllowsConfiguredFrontendOrigin() throws Exception {
		mockMvc.perform(options("/api/usuarios")
						.header("Origin", "http://localhost:3000")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
	}

	@Test
	void corsPreflightRejectsUnconfiguredOrigin() throws Exception {
		mockMvc.perform(options("/api/usuarios")
						.header("Origin", "https://untrusted.example")
						.header("Access-Control-Request-Method", "POST"))
				.andExpect(status().isForbidden())
				.andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
	}
}
