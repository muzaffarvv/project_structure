package com.example.demo.service;

import com.example.demo.model.Order;
import com.example.demo.model.Payment;
import com.example.demo.repository.PaymentRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@Log4j2
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepo paymentRepo;
    private final PaymentHistoryService paymentHistoryService;

    @Transactional
    public void process(Order order, BigDecimal amount) {
        if (paymentRepo.existsByOrder(order)) {
            throw new IllegalStateException("Order already paid!");
        }

        BigDecimal currentPaid = order.getPaidAmount() == null ? BigDecimal.ZERO : order.getPaidAmount();
        order.setPaidAmount(currentPaid.add(amount));

        Payment payment = Payment.builder()
                .order(order)
                .amount(amount)
                .paid(true)
                .paidAt(Instant.now())
                .build();

        paymentRepo.save(payment);
        paymentHistoryService.save(order, amount);

        log.info("User {} paid {} for order {}", order.getUser().getId(), amount, order.getId());
    }
}
