package com.example.demo.model;

import com.example.demo.base.BaseModel;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "files")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class File extends BaseModel {

    @Column(name = "org_name")
    private String orgName;

    @Column(name = "key_name")
    private String key_name;

    @Column(name = "size")
    private int size;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;
}
