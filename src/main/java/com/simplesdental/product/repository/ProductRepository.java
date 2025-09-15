package com.simplesdental.product.repository;

import com.simplesdental.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    @Query("SELECT MAX(p.codeInt) FROM Product p")
    Optional<Integer> findMaxCodeInt();
}