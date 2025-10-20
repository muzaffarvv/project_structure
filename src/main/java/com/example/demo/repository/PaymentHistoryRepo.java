package com.example.demo.repository;

import com.example.demo.model.PaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentHistoryRepo extends JpaRepository<PaymentHistory, String> {

}
