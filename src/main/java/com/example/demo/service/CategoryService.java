package com.example.demo.service;

import com.example.demo.dto.CategoryDTO;
import com.example.demo.exceptions.CategoryNotFoundException;
import com.example.demo.model.Category;
import com.example.demo.repository.CategoryRepo;
import com.example.demo.utils.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class CategoryService {
    private final CategoryRepo categoryRepo;

    @Transactional
    public Category getById(String id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found, id:" + id ));
    }

    @Transactional
    public List<Category> getAll() {
        return categoryRepo.findAll();
    }

    @Transactional
    public Category save(CategoryDTO  categoryDTO) {
        Category category = Category.builder()
                .name(categoryDTO.name())
                .parentId(categoryDTO.parentId())
                .build();
        category.setCreatedBy(CurrentUser.getCurrentUser());
        log.info("Created category {}", category);
        return categoryRepo.save(category);
    }

    @Transactional
    public Category update(String id, CategoryDTO categoryDTO) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Category ID must not be null or blank");
        }

        Category category = getById(id);

        category.setName(categoryDTO.name());
        category.setParentId(categoryDTO.parentId());

        log.info("Category updated {}", category);
        return categoryRepo.save(category);
    }

    @Transactional
    public void deleteById(String id) {
        categoryRepo.deleteById(id);
    }


}

