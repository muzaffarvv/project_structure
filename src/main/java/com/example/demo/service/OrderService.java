package com.example.demo.service;

import com.example.demo.dto.OrderItemRequestDTO;
import com.example.demo.dto.OrderResponseDTO;
import com.example.demo.enums.OrderStatus;
import com.example.demo.exceptions.BadRequestException;
import com.example.demo.exceptions.OrderNotFoundException;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Product;
import com.example.demo.repository.OrderRepo;
import com.example.demo.utils.ResponseBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepo orderRepo;
    private final OrderItemService orderItemService;
    private final PaymentService paymentService;
    private final ProductService productService;
    private final UserService userService;

    public Order create(String userId) {
        return orderRepo.findByUserIdAndStatus(userId, OrderStatus.CART)
                .orElseGet(() -> {
                    Order order = Order.builder()
                            .user(userService.getById(userId))
                            .totalAmount(BigDecimal.ZERO)
                            .discountAmount(BigDecimal.ZERO)
                            .paidAmount(BigDecimal.ZERO)
                            .status(OrderStatus.CART)
                            .items(new ArrayList<>())
                            .build();
                    return orderRepo.save(order);
                });
    }

    public OrderResponseDTO addItem(String userId, OrderItemRequestDTO dto) {
        if (dto.getQuantity() <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }

        Product product = productService.getById(dto.getProductId());
        Order order = create(userId);

        OrderItem existing = order.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(dto.getProductId()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            int newQty = existing.getQuantity() + dto.getQuantity();
            existing.setQuantity(newQty);
            existing.setTotalPrice(existing.getUnitPrice().multiply(BigDecimal.valueOf(newQty)));
            log.info("Product {} quantity updated to {}", product.getName(), newQty);
        } else {
            OrderItem newItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(dto.getQuantity())
                    .unitPrice(product.getPrice())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity())))
                    .build();
            order.getItems().add(newItem);
            log.info("Product {} added to order {}", product.getName(), order.getId());
        }

        recalculateTotal(order);
        orderRepo.save(order);

        return ResponseBuilder.fromOrder(order);
    }


    public void clear(String userId, String orderId) {
        Order order = orderRepo.findById(orderId).orElse(new Order());

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Order does not belong to current user");
        }

        if (order.getStatus() != OrderStatus.CART) {
            throw new IllegalStateException("Only active cart can be cleared");
        }

        if (order.getItems() != null && !order.getItems().isEmpty()) {
            orderItemService.deleteAllByOrderId(orderId);
            order.getItems().clear();
        }

        order.setTotalAmount(BigDecimal.ZERO);
        order.setPaidAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.CANCELLED);

        orderRepo.save(order);
        log.info("User '{}' cleared order: {}", userId, orderId);
    }

    public OrderResponseDTO removeItem(String userId, String itemId) {
        Order order = getWithUserId(userId);

        if (order.getItems() != null) {
            order.getItems().removeIf(i -> i.getId().equals(itemId));
        }

        orderItemService.deleteById(itemId);
        recalculateTotal(order);
        orderRepo.save(order);
        return ResponseBuilder.fromOrder(order);
    }

    protected void recalculateTotal(Order order) {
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

    @Transactional(readOnly = true)
    public OrderResponseDTO getByUser(String userId) {
        Order order = orderRepo.findByUserIdAndStatus(userId, OrderStatus.CART)
                .orElse(new Order());
        return ResponseBuilder.fromOrder(order);
    }

    public Order getWithUserId(String userId) {
        return orderRepo.findByUserIdAndStatus(userId, OrderStatus.CART)
                .orElseThrow(() -> new OrderNotFoundException("Active order not found for user: " + userId));
    }

    public OrderResponseDTO getById(String id) {
        return ResponseBuilder.fromOrder(orderRepo.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found by id: " + id)));
    }

    @Transactional(readOnly = true)
    public List<Order> getAll(String userId) {
        return orderRepo.findAllByUserId(userId);
    }

    public Order pay(Order order, BigDecimal amount) {
        paymentService.process(order, amount);
        order.setStatus(OrderStatus.PAID);
        return orderRepo.save(order);
    }
}
