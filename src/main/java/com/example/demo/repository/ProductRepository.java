package com.example.demo.repository;

import com.example.demo.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {

    @Query("select p from Product p where p.deleted = false")
    List<Product> findAllActive();

    @Query("select p from Product p where p.id = :id and p.deleted = false")
    Optional<Product> findActiveById(@Param("id") String id);

    @Query("select p from Product p where p.deleted = true")
    List<Product> findAllDeleted();

    @Query("select p from Product p order by p.deleted asc")
    List<Product> findAllOrderByDeleted();
}
