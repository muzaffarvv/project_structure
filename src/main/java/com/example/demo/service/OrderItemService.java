package com.example.demo.service;

import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Product;
import com.example.demo.repository.OrderItemRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepo orderItemRepo;

    @Transactional
    public OrderItem create(Order order, Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        BigDecimal unitPrice = Optional.ofNullable(product.getPrice())
                .orElseThrow(() -> new IllegalArgumentException("Product price is missing"));

        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));

        OrderItem orderItem = OrderItem.builder()
                .order(order)
                .product(product)
                .quantity(quantity)
                .totalPrice(totalPrice)
                .build();

        OrderItem saved = orderItemRepo.save(orderItem);
        log.info("Added item {} (x{}) to order {}", product.getName(), quantity, order.getId());

        return saved;
    }

    @Transactional
    public void deleteById(String id) {
        if (!orderItemRepo.existsById(id)) {
            log.warn("Attempt to delete non-existing order item: {}", id);
            return;
        }
        orderItemRepo.deleteById(id);
        log.info("Order item {} deleted", id);
    }

    public void deleteAllByOrderId(String orderId) {
        orderItemRepo.deleteAllByOrderId(orderId);
    }


}
