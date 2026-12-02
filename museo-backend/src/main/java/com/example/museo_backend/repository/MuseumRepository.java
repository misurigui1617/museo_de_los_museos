package com.example.museo_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.museo_backend.model.Museum;

public interface MuseumRepository extends JpaRepository<Museum, String> {
}
