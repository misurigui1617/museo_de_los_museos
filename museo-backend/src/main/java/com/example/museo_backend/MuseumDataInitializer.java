package com.example.museo_backend;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.example.museo_backend.model.Museum;
import com.example.museo_backend.repository.MuseumRepository;

@Component
public class MuseumDataInitializer implements ApplicationRunner {

	private final MuseumRepository museumRepository;

	public MuseumDataInitializer(MuseumRepository museumRepository) {
		this.museumRepository = museumRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (museumRepository.count() != 0) {
			return;
		}

		museumRepository.save(new Museum("1", "Museo Nacional de Bellas Artes", "Chile",
				"Santiago", "Colección de arte chileno e internacional.", "Arte",
				"", "", 0, -33.435, -70.660, false));
		museumRepository.save(new Museum("2", "Museo Histórico Nacional", "Chile",
				"Santiago", "Exhibiciones sobre la historia de Chile.", "Historia",
				"", "", 0, -33.437, -70.650, false));
	}
}
