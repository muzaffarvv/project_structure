package com.example.demo.controller;

import com.example.demo.dto.BrandDTO;
import com.example.demo.exceptions.ResponseVO;
import com.example.demo.model.Brand;
import com.example.demo.service.BrandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/brand")
@RequiredArgsConstructor
@Log4j2
public class BrandController {

    private final BrandService brandService;

    @PostMapping
    public ResponseEntity<ResponseVO<Brand>> createBrand(
            @Valid @RequestBody BrandDTO dto
    ) {
        Brand brand = brandService.save(dto);

        log.info("Brand created {}", brand);
        return ResponseEntity.ok(new ResponseVO<>(brand));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseVO<Brand>> updateBrand(
            @PathVariable String id,
            @Valid @RequestBody BrandDTO dto
    ) {
        Brand brand = brandService.updateBrand(id, dto);

        log.info("Brand updated {}", brand);
        return ResponseEntity.ok(new ResponseVO<>(brand));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseVO<String>> deleteBrand(@PathVariable String id) {
        brandService.deleteBrandById(id);
        log.info("Delete Brand id: {}", brandService.getBrandById(id));
        return ResponseEntity.ok(new ResponseVO<>("Brand deleted "));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseVO<Brand>> getBrandById(@PathVariable String id) {
        log.info("Get Brand id : {}", id);
        return ResponseEntity.ok(new ResponseVO<>(brandService.getBrandById(id)));
    }

    @GetMapping
    public ResponseEntity<ResponseVO<List<Brand>>> getAllBrands() {
        return ResponseEntity.ok(new ResponseVO<>(brandService.getAll()));
    }
}
