package com.hulkhiretech.payment.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hulkhiretech.payment.entity.MerchantPaymentRequestEntity;

public interface MerchantPaymentRequestRepository
        extends JpaRepository<MerchantPaymentRequestEntity, Long> {

    Optional<MerchantPaymentRequestEntity> findByMerchantTxnReference(
            String merchantTxnReference);

    long countByEndUserIdAndCreatedAtAfter(
            String endUserId, LocalDateTime startTime);

    // boolean existsByMerchantTxnReference(String merchantTxnReference);
}