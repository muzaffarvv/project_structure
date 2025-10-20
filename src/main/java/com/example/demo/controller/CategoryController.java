package com.example.demo.controller;

import com.example.demo.dto.CategoryDTO;
import com.example.demo.exceptions.ResponseVO;
import com.example.demo.model.Category;
import com.example.demo.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
@Log4j2
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<ResponseVO<Category>> createCategory(
            @Valid @RequestBody CategoryDTO dto) {
        Category category = categoryService.save(dto);

        log.info("Category created: {}", category);
        return ResponseEntity.ok(new ResponseVO<>(category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseVO<Category>> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody CategoryDTO dto
    ) {
        Category category = categoryService.update(id, dto);

        log.info("Category updated: {}", category);
        return ResponseEntity.ok(new ResponseVO<>(category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseVO<String>> deleteCategory(@PathVariable String id) {
        categoryService.deleteById(id);
        log.info("Delete Category id: {}", id);
        return ResponseEntity.ok(new ResponseVO<>("Category deleted"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseVO<Category>> getCategoryById(@PathVariable String id) {
        log.info("Get Category id: {}", id);
        return ResponseEntity.ok(new ResponseVO<>(categoryService.getById(id)));
    }

    @GetMapping
    public ResponseEntity<ResponseVO<List<Category>>> getAllCategories() {
        return ResponseEntity.ok(new ResponseVO<>(categoryService.getAll()));
    }

}
