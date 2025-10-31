package com.example.demo.model;

import com.example.demo.base.BaseModel;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderItem extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice; // snapshot

    @Column(name = "quantity", nullable = false)
    @Positive
    private int quantity;

    @Column(name = "total_price", nullable = false)
    private BigDecimal totalPrice; // unitPrice * quantity
}
