package com.example.demo.service;

import com.example.demo.dto.ProductDTO;
import com.example.demo.exceptions.ProductNotFoundException;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.utils.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class ProductService {

    private final ProductRepo productRepo;
    private final BrandService brandService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final FileStorageService fileStorageService;

    @Transactional
    public Product save(ProductDTO dto, List<MultipartFile> files) {

        Brand brand = dto.brandId() != null ? brandService.getById(dto.brandId()) : null;
        Category category = dto.categoryId() != null ? categoryService.getById(dto.categoryId()) : null;
        List<Tag> tags = dto.tagIds() != null ? tagService.getAllByIds(dto.tagIds()) : null;

        List<File> savedFiles = fileStorageService.save(files);

        Product product = Product.builder()
                .name(dto.name())
                .description(dto.description())
                .price(dto.price() != null ? dto.price() : BigDecimal.valueOf(0))
                .profit(dto.profit() != null ? dto.profit() : 0)
                .weight(dto.weight() != null ? dto.weight() : 0.0)
                .brand(brand)
                .category(category)
                .tags(tags)
                .build();

        for (File f : savedFiles) {
            f.setProduct(product);
        }

        product.setCreatedBy(CurrentUser.getCurrentUser());

        log.info("Product saved: {}", product);
        return productRepo.save(product);
    }

    @Transactional
    public Product update(String id, ProductDTO dto, List<MultipartFile> files) {
        Product product = getById(id);

        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price() != null ? dto.price() : BigDecimal.valueOf(0));
        product.setProfit(dto.profit() != null ? dto.profit() : 0);
        product.setWeight(dto.weight() != null ? dto.weight() : 0.0);
        if (dto.brandId() != null) {
            product.setBrand(brandService.getById(dto.brandId()));
        }
        if (dto.categoryId() != null) {
            product.setCategory(categoryService.getById(dto.categoryId()));
        }
        if (dto.tagIds() != null && !dto.tagIds().isEmpty()) {
            product.setTags(tagService.getAllByIds(dto.tagIds()));
        }
        log.info("Update product: id={}, brandId={}, categoryId={}, tagIds={}",
                id, dto.brandId(), dto.categoryId(), dto.tagIds());

        Product updated = productRepo.save(product);

        if (files != null && !files.isEmpty()) {
            List<File> oldFiles = fileStorageService.findAllByProduct(product);

            oldFiles.forEach(oldFile -> fileStorageService.delete(oldFile.getKey_name()));
            fileStorageService.deleteAll(oldFiles);

            List<File> newFiles = fileStorageService.save(files);
            newFiles.forEach(file -> file.setProduct(product));
        }

        log.info("Product updated: id={}, name={}", updated.getId(), updated.getName());
        return updated;
    }

    @Transactional
    public void deleteById(String id) {
        Product product = getById(id);

        product.setDeleted(true);
        productRepo.save(product);
        log.info("Product deleted: {}", product);
    }

    @Transactional
    public Product getById(String id) {
        return productRepo.findActiveById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found, id: " + id));
    }

    @Transactional
    public List<Product> getAllNonDeleted() {
        return productRepo.findAllActive();
    }

    @Transactional
    public List<Product> getAllDeleted() {
        return productRepo.findAllDeleted();
    }

    @Transactional
    public List<Product> getAllOrderedByDeleted() {
        return productRepo.findAllOrderByDeleted();
    }


}

