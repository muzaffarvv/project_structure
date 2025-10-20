package com.example.demo.service;

import com.example.demo.enums.OrderStatus;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.User;
import com.example.demo.repository.OrderRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;

@Service
@Log4j2
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepo orderRepo;
    private final OrderItemService orderItemService;
    private final PaymentService paymentService;

    @Transactional
    public Order create(User user) {
        return orderRepo.findByUserAndStatus(user, OrderStatus.CART)
                .orElseGet(() -> {
                    Order order = Order.builder()
                            .user(user)
                            .status(OrderStatus.CART)
                            .totalAmount(BigDecimal.ZERO)
                            .discountAmount(BigDecimal.ZERO)
                            .paidAmount(BigDecimal.ZERO)
                            .items(new ArrayList<>())
                            .build();
                    return orderRepo.save(order);
                });
    }

    @Transactional
    public Order addItem(Order order, OrderItem item) {
        if (order.getItems() == null) {
            order.setItems(new ArrayList<>());
        }
        order.getItems().add(item);
        recalculateTotal(order);
        return orderRepo.save(order);
    }

    @Transactional
    public void clear(Order order) {
        if (order.getItems() != null) {
            order.getItems().clear();
        }

        order.setTotalAmount(BigDecimal.ZERO);
        order.setPaidAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.CART);

        orderRepo.save(order);
        log.info("Order cleared: {}", order.getId());
    }

    @Transactional
    public void removeItem(Order order, String itemId) {
        if (order.getItems() != null) {
            order.getItems().removeIf(i -> i.getId().equals(itemId));
        }
        orderItemService.deleteById(itemId);
        recalculateTotal(order);
        orderRepo.save(order);
    }

    @Transactional
    public void recalculateTotal(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            order.setTotalAmount(BigDecimal.ZERO);
            return;
        }

        BigDecimal total = order.getItems().stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalAmount(total);
        log.debug("Order {} total recalculated: {}", order.getId(), total);
    }

    @Transactional
    public Order pay(Order order, BigDecimal amount) {
        paymentService.process(order, amount);
        order.setStatus(OrderStatus.PAID);
        return orderRepo.save(order);
    }

    @Transactional(readOnly = true)
    public Order getById(User user) {
        return orderRepo.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }
}
