package com.example.demo.controller;

import com.example.demo.dto.ProductDTO;
import com.example.demo.exceptions.ResponseVO;
import com.example.demo.model.Product;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
@Log4j2
public class ProductController {

    private final ProductService productService;

    @PostMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<ResponseVO<ProductDTO>> createProduct(
            @Valid @RequestPart("product") ProductDTO productDTO,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) {
        log.info("Create new product: {}", productDTO);
        Product saved = productService.save(productDTO, files);
        log.info("Product saved successfully: {}", saved.getName());
        return ResponseEntity.ok(new ResponseVO<>(ProductDTO.from(saved)));
    }

    @PutMapping(value = "/{id}", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseVO<ProductDTO>> updateProduct(
            @PathVariable String id,
            @RequestPart("product") ProductDTO dto,
            @RequestParam(value = "files", required = false) List<MultipartFile> files
    ) {
        log.info("Updating product: {}", dto);
        Product updated = productService.update(id, dto, files);
        log.info("Product updated successfully: {}", updated.getName());
        return ResponseEntity.ok(new ResponseVO<>(ProductDTO.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseVO<String>> delete(@PathVariable String id) {
        productService.deleteById(id);
        return ResponseEntity.ok(new ResponseVO<>("Product deleted successfully"));
    }

    @GetMapping
    public ResponseEntity<ResponseVO<List<ProductDTO>>> getAll() {
        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        log.info("User {} requested all active products", userDetails.getUsername());

        List<ProductDTO> products = productService.getAllNonDeleted()
                .stream()
                .map(ProductDTO::from)
                .toList();

        return ResponseEntity.ok(new ResponseVO<>(products));
    }

    @GetMapping("/deleted")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseVO<List<ProductDTO>>> getAllDeleted() {
        List<ProductDTO> deletedProducts = productService.getAllDeleted()
                .stream()
                .map(ProductDTO::from)
                .toList();

        return ResponseEntity.ok(new ResponseVO<>(deletedProducts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseVO<ProductDTO>> getById(@PathVariable String id) {
        log.info("Get product by id: {}", id);
        Product product = productService.getById(id);
        return ResponseEntity.ok(new ResponseVO<>(ProductDTO.from(product)));
    }
}
