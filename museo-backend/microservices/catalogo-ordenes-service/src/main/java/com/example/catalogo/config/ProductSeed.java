package com.example.catalogo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.catalogo.model.Product;
import com.example.catalogo.model.ProductType;
import com.example.catalogo.repository.ProductRepository;

@Component
public class ProductSeed implements CommandLineRunner {
	private final ProductRepository productRepository;

	public ProductSeed(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public void run(String... args) {
		createIfMissing("Curso: Curaduría y Exposición Museográfica", "Cursos", ProductType.COURSE,
				45000.0, 12,
				"Capacitación profesional sobre diseño de exhibiciones, narrativa visual y conservación.");
		createIfMissing("Publicación: Anuario de Museos de Iberoamérica", "Publicaciones", ProductType.PRODUCT,
				18500.0, 25,
				"Edición impresa con análisis de más de 120 galerías y centros culturales regionales.");
		createIfMissing("Kit de Conservación Preventiva de Papel", "Materiales", ProductType.PRODUCT,
				32000.0, 8,
				"Insumos especializados libre de ácido para la preservación de manuscritos e impresos.");
		createIfMissing("Taller Virtual: Mediación Cultural y Audiencias", "Cursos", ProductType.COURSE,
				28000.0, 15,
				"Estrategias participativas para la fidelización de visitantes e integración escolar.");
	}

	private void createIfMissing(String name, String category, ProductType type, double price, int stock,
			String description) {
		boolean alreadyExists = productRepository.findAll().stream()
				.anyMatch(product -> name.equals(product.getName()));
		if (alreadyExists) {
			return;
		}

		Product product = new Product();
		product.setName(name);
		product.setCategory(category);
		product.setType(type);
		product.setPrice(price);
		product.setStock(stock);
		product.setAvailable(true);
		product.setDescription(description);
		product.setImageUrl("");
		productRepository.save(product);
	}
}
