package com.paybridge.repository;

import com.paybridge.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByMerchantOrderId(String merchantOrderId);
    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);
    boolean existsByMerchantOrderId(String merchantOrderId);
    List<Payment> findAllByMerchantOrderId(String merchantOrderId);
}
