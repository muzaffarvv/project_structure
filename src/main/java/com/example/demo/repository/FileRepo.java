package com.example.demo.repository;

import com.example.demo.model.File;
import com.example.demo.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileRepo extends JpaRepository<File, String> {
    List<File> findAllByProduct(Product product);
}
