package com.example.catalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.catalogo.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
