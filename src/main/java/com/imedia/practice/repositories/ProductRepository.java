package com.imedia.practice.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


import com.imedia.practice.entities.Product;


public interface ProductRepository extends JpaRepository<Product,Long> {
    Optional<Product> findByName(String name);
    
}
