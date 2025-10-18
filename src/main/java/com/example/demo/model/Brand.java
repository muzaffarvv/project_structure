package com.example.demo.model;

import com.example.demo.base.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "brands")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Brand extends BaseModel {

    @Column(name = "name", unique = true)
    private String name;

    @Column(name = "country")
    private String country;

}
