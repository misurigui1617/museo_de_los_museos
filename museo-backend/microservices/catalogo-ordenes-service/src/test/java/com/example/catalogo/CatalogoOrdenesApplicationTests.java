package com.example.catalogo;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.catalogo.exception.ResourceNotFoundException;
import com.example.catalogo.model.Product;
import com.example.catalogo.repository.OrderRepository;
import com.example.catalogo.repository.ProductRepository;
import com.example.catalogo.service.UserServiceClient;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogoOrdenesApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private ProductRepository productRepository;

	@MockitoBean
	private UserServiceClient userServiceClient;

	private Long productId;

	@BeforeEach
	void setUp() {
		orderRepository.deleteAll();
		productRepository.deleteAll();
		Product product = new Product();
		product.setName("Entrada museo");
		product.setPrice(12.50);
		productId = productRepository.save(product).getId();
	}

	@Test
	void createsOrderWithComputedTotal() throws Exception {
		doNothing().when(userServiceClient).requireExistingUser(42L);

		mockMvc.perform(post("/api/ordenes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":42,"items":[{"productId":%d,"quantity":2}],"shippingAddress":"Calle 123","isInternational":false}
								""".formatted(productId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.productId").value(productId))
				.andExpect(jsonPath("$.userId").value(42))
				.andExpect(jsonPath("$.quantity").value(2))
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.subtotal").value(25.0))
				.andExpect(jsonPath("$.shippingCost").value(7000.0))
				.andExpect(jsonPath("$.total").value(7025.0))
				.andExpect(jsonPath("$.items[0].productCourse.name").value("Entrada museo"))
				.andExpect(jsonPath("$.items[0].quantity").value(2));
	}

	@Test
	void createsMultiItemOrderAndUpdatesItsStatus() throws Exception {
		doNothing().when(userServiceClient).requireExistingUser(42L);
		Product secondProduct = new Product();
		secondProduct.setName("Catálogo");
		secondProduct.setPrice(10.00);
		secondProduct.setStock(5);
		Long secondProductId = productRepository.save(secondProduct).getId();

		String response = mockMvc.perform(post("/api/ordenes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":42,"items":[{"productId":%d,"quantity":2},{"productId":%d,"quantity":1}],"shippingAddress":"Calle 123","isInternational":true}
								""".formatted(productId, secondProductId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.quantity").value(3))
				.andExpect(jsonPath("$.items.length()").value(2))
				.andExpect(jsonPath("$.subtotal").value(35.0))
				.andExpect(jsonPath("$.shippingCost").value(34000.0))
				.andExpect(jsonPath("$.total").value(34035.0))
				.andReturn()
				.getResponse()
				.getContentAsString();
		Long orderId = Long.valueOf(response.replaceAll("(?s).*?\"id\":(\\d+).*", "$1"));

		mockMvc.perform(put("/api/ordenes/{id}/estado", orderId)
						.param("status", "CONFIRMED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CONFIRMED"));
	}

	@Test
	void rejectsMissingOrInvalidOrderFields() throws Exception {
		mockMvc.perform(post("/api/ordenes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":42,"items":[{"productId":%d}],"shippingAddress":"Calle 123","isInternational":false}
								""".formatted(productId)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));

		mockMvc.perform(post("/api/ordenes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":42,"items":[{"productId":%d,"quantity":0}],"shippingAddress":"Calle 123","isInternational":false}
								""".formatted(productId)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.error").value("Bad Request"));
	}

	@Test
	void returnsNotFoundForMissingOrdersProductsAndUsers() throws Exception {
		mockMvc.perform(get("/api/ordenes/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));

		mockMvc.perform(get("/api/productos/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));

		doThrow(new ResourceNotFoundException("Usuario no encontrado: 99"))
				.when(userServiceClient).requireExistingUser(99L);
		mockMvc.perform(post("/api/ordenes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":99,"items":[{"productId":%d,"quantity":1}],"shippingAddress":"Calle 123","isInternational":false}
								""".formatted(productId)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void returnsNotFoundWhenOrderReferencesMissingProduct() throws Exception {
		mockMvc.perform(post("/api/ordenes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":42,"items":[{"productId":999999,"quantity":1}],"shippingAddress":"Calle 123","isInternational":false}
								"""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void rejectsOrderWhenStockIsInsufficient() throws Exception {
		doNothing().when(userServiceClient).requireExistingUser(42L);

		mockMvc.perform(post("/api/ordenes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":42,"items":[{"productId":%d,"quantity":16}],"shippingAddress":"Calle 123","isInternational":false}
								""".formatted(productId)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void deletingOrderRestoresReservedStock() throws Exception {
		doNothing().when(userServiceClient).requireExistingUser(42L);
		String response = mockMvc.perform(post("/api/ordenes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":42,"items":[{"productId":%d,"quantity":2}],"shippingAddress":"Calle 123","isInternational":false}
								""".formatted(productId)))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		Long orderId = Long.valueOf(response.replaceAll("(?s).*?\"id\":(\\d+).*", "$1"));

		mockMvc.perform(delete("/api/ordenes/{id}", orderId))
				.andExpect(status().isNoContent());

		org.junit.jupiter.api.Assertions.assertEquals(
				15, productRepository.findById(productId).orElseThrow().getStock());
	}

	@Test
	void corsPreflightAllowsConfiguredFrontendOrigin() throws Exception {
		mockMvc.perform(options("/api/ordenes")
						.header("Origin", "http://localhost:3000")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
	}

	@Test
	void corsPreflightRejectsUnconfiguredOrigin() throws Exception {
		mockMvc.perform(options("/api/ordenes")
						.header("Origin", "https://untrusted.example")
						.header("Access-Control-Request-Method", "POST"))
				.andExpect(status().isForbidden())
				.andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
	}
}
