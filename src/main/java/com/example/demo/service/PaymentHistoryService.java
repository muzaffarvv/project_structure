package com.example.demo.service;

import com.example.demo.model.Order;
import com.example.demo.model.PaymentHistory;
import com.example.demo.repository.PaymentHistoryRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@Log4j2
@RequiredArgsConstructor
public class PaymentHistoryService {

    private final PaymentHistoryRepo paymentHistoryRepo;

    @Transactional
    public void save(Order order, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid payment amount");
        }

        PaymentHistory history = PaymentHistory.builder()
                .order(order)
                .amount(amount)
                .paidAt(Instant.now())
                .build();

        paymentHistoryRepo.save(history);
        log.info("Payment history recorded for order {} amount {}", order.getId(), amount);
    }
}
