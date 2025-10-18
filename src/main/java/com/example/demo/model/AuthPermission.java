package com.example.demo.model;

import com.example.demo.base.BaseModel;
import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "permissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthPermission extends BaseModel {

    @Column(nullable = false, unique = true, length = 75)
    private String code;

    @Column(nullable = false, length = 75)
    private String name;
}
