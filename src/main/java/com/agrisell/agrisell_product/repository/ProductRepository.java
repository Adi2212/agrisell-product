package com.agrisell.agrisell_product.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.agrisell.agrisell_product.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
