package com.Payment_Gateway.entity;

import java.sql.Timestamp;
import java.util.List;

import com.Payment_Gateway.entity.enums.MerchantStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "merchants")

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_name", nullable = false)
    private String businessName;

    @Column(name = "contact_name", nullable = false)
    private String contactName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String phone;

    // ==========================================
    // Password (JWT Authentication)
    // ==========================================

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private MerchantStatus status;

    @Column(name = "created_at")
    private Timestamp createdAt;

    @Column(name = "updated_at")
    private Timestamp updatedAt;

    @OneToMany(mappedBy = "merchant")
    private List<ApiKey> apiKeys;

    @OneToMany(mappedBy = "merchant")
    private List<Payment> payments;

    @OneToMany(mappedBy = "merchant")
    private List<Webhook> webhooks;

    @OneToMany(mappedBy = "merchant")
    private List<AuditLog> auditLogs;

}