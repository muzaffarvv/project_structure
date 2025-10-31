package com.example.demo.repository;

import com.example.demo.enums.OrderStatus;
import com.example.demo.model.Order;
import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepo extends JpaRepository<Order, String> {

    Optional<Order> findByUserIdAndStatus(String userId, OrderStatus status);

    Optional<Order> findByUserId(String userId);

    List<Order> findAllByUserId(String userId);

    List<Order> findAllByStatus(OrderStatus status);

}
