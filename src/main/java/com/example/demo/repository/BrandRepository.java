package com.example.demo.repository;

import com.example.demo.model.Brand;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrandRepository extends CrudRepository<Brand, String> {
    Optional<Brand> findFirstByName(String name);
    List<Brand> findAll();
}
