package com.example.demo.dto;

import lombok.Data;

@Data
public class OrderItemRequestDTO {

    private String productId;
    private int quantity;

}

