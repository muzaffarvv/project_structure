package com.example.demo.service;

import com.example.demo.dto.BrandDTO;
import com.example.demo.exceptions.BrandNotFoundException;
import com.example.demo.model.Brand;
import com.example.demo.repository.BrandRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class BrandService {

    private final BrandRepository brandRepo;

    @Transactional
    public Brand save(BrandDTO dto) {
        Brand brand = Brand.builder()
                .name(dto.name())
                .country(dto.country())
                .build();
        log.info("Brand created{}", brand);
        return brandRepo.save(brand);
    }

    @Transactional
    public Brand updateBrand(String id, BrandDTO dto) {
        Brand brand = getBrandById(id);

        brand.setName(dto.name());
        brand.setCountry(dto.country());
        log.info("Brand updated, old brand id: {}, new Brand: {}", id, brand);
        return brandRepo.save(brand);
    }

    @Transactional
    public Brand getBrandById(String id) {
        return brandRepo.findById(id)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found, id" + id));
    }

    @Transactional
    public List<Brand> getAll() {
        return brandRepo.findAll();
    }

    @Transactional
    public void deleteBrandById(String id) {
        log.info("Brand deleted {}", id);
        brandRepo.deleteById(id);
    }

}
