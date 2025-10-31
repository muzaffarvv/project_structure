package com.example.demo.dto;

import com.example.demo.base.BaseModel;
import com.example.demo.model.Product;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.validator.constraints.UUID;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public record ProductDTO(
        @NotBlank(message = "Name is required")
        String name,

        String description,

        @PositiveOrZero(message = "must be 0 or bigger")
        Integer weight,

        @Positive(message = "must be greater than 0")
        BigDecimal price,

        @PositiveOrZero(message = "must be 0 or bigger")
        Integer profit,

        @UUID
        String brandId,

        @UUID
        String categoryId,

        List<String> tagIds,
        List<String> newTags
) {
    public ProductDTO {
        if (tagIds == null) tagIds = new ArrayList<>();
        if (newTags == null) newTags = new ArrayList<>();
    }

    public static ProductDTO from(Product p) {
        return new ProductDTO(
                p.getName(),
                p.getDescription(),
                p.getWeight() != null ? p.getWeight().intValue() : 0,
                p.getPrice(),
                p.getProfit(),
                p.getBrand() != null ? p.getBrand().getId() : null,
                p.getCategory() != null ? p.getCategory().getId() : null,
                p.getTags() != null ? p.getTags().stream().map(BaseModel::getId).toList() : List.of(),
                List.of()
        );
    }

}
