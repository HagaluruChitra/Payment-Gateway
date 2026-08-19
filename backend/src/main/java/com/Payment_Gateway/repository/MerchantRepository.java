package com.Payment_Gateway.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.Payment_Gateway.entity.Merchant;
import com.Payment_Gateway.entity.enums.MerchantStatus;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {

    // =========================================================
    // Authentication
    // =========================================================

    Optional<Merchant> findByEmail(String email);

    Optional<Merchant> findByPhone(String phone);

    Optional<Merchant> findByEmailAndStatus(
            String email,
            MerchantStatus status);

    // =========================================================
    // Business Rules
    // =========================================================

    Optional<Merchant> findByBusinessName(String businessName);

    List<Merchant> findByStatus(MerchantStatus status);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByBusinessName(String businessName);

}