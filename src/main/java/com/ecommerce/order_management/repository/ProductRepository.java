package com.ecommerce.order_management.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecommerce.order_management.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
Page<Product> findByActiveTrue(Pageable pageable);
Page<Product> findByCategoryAndActiveTrue(String category, Pageable pageable);
List<Product> findByStockLessThan(int threshold); // Alertes stock
}