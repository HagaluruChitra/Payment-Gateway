package com.Payment_Gateway.dto.merchant;

import com.Payment_Gateway.entity.enums.MerchantStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MerchantResponse {

    private Long id;

    private String businessName;

    private String contactName;

    private String email;

    private String phone;

    private MerchantStatus status;
}