package com.Payment_Gateway.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.Payment_Gateway.entity.Webhook;
import com.Payment_Gateway.entity.enums.WebhookStatus;

@Repository
public interface WebhookRepository extends JpaRepository<Webhook, Long> {

    List<Webhook> findByMerchant_Id(Long merchantId);

    @Query("SELECT w FROM Webhook w WHERE w.payment.id = :paymentId")
    List<Webhook> findByPayment_Id(Long paymentId);

    List<Webhook> findByStatus(WebhookStatus status);

}