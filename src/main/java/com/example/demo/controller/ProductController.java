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
    public ResponseEntity<ResponseVO<Product>> createProduct(
            @Valid @RequestPart("product") ProductDTO productDTO,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) {
        log.info("Create a new product: {}", productDTO);
        log.info("Number of downloaded files: {}", files != null ? files.size() : 0);

        Product product = productService.save(productDTO, files);

        log.info("New Product saqlandi: {}", product);
        return ResponseEntity.ok(new ResponseVO<>(product));
    }

    @PutMapping(value = "/{id}", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseVO<Product>> updateProduct(
            @PathVariable String id,
            @RequestPart("product") ProductDTO dto,
            @RequestParam(value = "files", required = false) List<MultipartFile> files
    ) {
        log.info("Update a product: {}", dto);
        log.info("Number of downloaded files: {}", files != null ? files.size() : 0);
        Product product = productService.update(id, dto, files);
        log.info("Product updated: {}", product);
        return ResponseEntity.ok(new ResponseVO<>(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseVO<String>> delete(@PathVariable String id) {
        productService.deleteById(id);
        return ResponseEntity.ok(new ResponseVO<>("Product deleted"));
    }

    @GetMapping//       getAllActiveProducts
    public ResponseEntity<ResponseVO<List<Product>>> getAll() {
        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        log.info("Productlarni ko'rayotgan user: {}", userDetails.getUsername());
        return ResponseEntity.ok(new ResponseVO<>(productService.getAllNonDeleted()));
    }

    @GetMapping("/deleted")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseVO<List<Product>>> getAllDeleted() {
        return ResponseEntity.ok(new ResponseVO<>(productService.getAllDeleted()));
    }


    @GetMapping("/{id}")
    public ResponseEntity<ResponseVO<Product>> getById(@PathVariable String id) {
        log.info("Get Product id : {}", id);
        return ResponseEntity.ok(new ResponseVO<>(productService.getById(id)));
    }

}
