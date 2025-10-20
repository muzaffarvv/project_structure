package com.example.demo.service;

import com.example.demo.dto.BrandDTO;
import com.example.demo.exceptions.BrandNotFoundException;
import com.example.demo.model.Brand;
import com.example.demo.repository.BrandRepo;
import com.example.demo.utils.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class BrandService {

    private final BrandRepo brandRepo;

    @Transactional
    public Brand save(BrandDTO dto) {
        Brand brand = Brand.builder()
                .name(dto.name())
                .country(dto.country())
                .build();
        brand.setCreatedBy(CurrentUser.getCurrentUser());
        log.info("Brand created{}", brand);
        return brandRepo.save(brand);
    }

    @Transactional
    public Brand update(String id, BrandDTO dto) {
        Brand brand = getById(id);

        brand.setName(dto.name());
        brand.setCountry(dto.country());
        log.info("Brand updated, old brand id: {}, new Brand: {}", id, brand);
        return brandRepo.save(brand);
    }

    @Transactional
    public Brand getById(String id) {
        return brandRepo.findById(id)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found, id" + id));
    }

    @Transactional
    public List<Brand> getAll() {
        return brandRepo.findAll();
    }

    @Transactional
    public void deleteById(String id) {
        log.info("Brand deleted {}", id);
        brandRepo.deleteById(id);
    }

}
