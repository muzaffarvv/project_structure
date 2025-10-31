package com.example.demo.controller;

import com.example.demo.dto.OrderItemRequestDTO;
import com.example.demo.dto.OrderResponseDTO;
import com.example.demo.exceptions.ResponseVO;
import com.example.demo.model.Order;
import com.example.demo.service.OrderService;
import com.example.demo.utils.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/orders")
@Log4j2
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private String getCurrentUserId() {
        return Objects.requireNonNull(CurrentUser.getCurrentUser()).getId();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseVO<OrderResponseDTO>> getOrder(@PathVariable String id) {
        log.info("Get Order with id: {}", id);
        return ResponseEntity.ok(new ResponseVO<>(orderService.getById(id)));
    }

    @GetMapping("/cart")
    public ResponseEntity<ResponseVO<OrderResponseDTO>> getCart() {
        String userId = getCurrentUserId();
        log.info("User '{}' o'z orderini ko'rmoqda", userId);
        return ResponseEntity.ok(new ResponseVO<>(orderService.getByUser(userId)));
    }

    @PostMapping("/add-product")
    public ResponseEntity<ResponseVO<OrderResponseDTO>> addItem(@RequestBody OrderItemRequestDTO item) {
        String userId = getCurrentUserId();
        log.info("User '{}' orderiga yangi item qo'shmoqda: {}", userId, item);
        return ResponseEntity.ok(new ResponseVO<>(orderService.addItem(userId, item)));
    }

    @DeleteMapping("/remove-product/{id}")
    public ResponseEntity<ResponseVO<OrderResponseDTO>> removeItem(@PathVariable("id") String itemId) {
        String userId = getCurrentUserId();
        log.info("User '{}' item {} ni o'chirmoqda", userId, itemId);
        return ResponseEntity.ok(new ResponseVO<>(orderService.removeItem(userId, itemId)));
    }

    @GetMapping("/history")
    public ResponseEntity<ResponseVO<List<Order>>> getOrderHistory() {
        String userId = getCurrentUserId();
        log.info("User '{}' o'z order tarixini ko'rmoqda", userId);
        return ResponseEntity.ok(new ResponseVO<>(orderService.getAll(userId)));
    }

    @PutMapping("/clear/{orderId}")
    public ResponseEntity<ResponseVO<String>> clearOrder(@PathVariable String orderId) {
        String userId = getCurrentUserId();
        orderService.clear(userId, orderId);
        log.info("User '{}' cleared order '{}'", userId, orderId);
        return ResponseEntity.ok(new ResponseVO<>("Order cleared successfully"));
    }

}