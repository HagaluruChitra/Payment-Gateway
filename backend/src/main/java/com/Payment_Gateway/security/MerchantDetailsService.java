package com.Payment_Gateway.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.Payment_Gateway.entity.Merchant;
import com.Payment_Gateway.repository.MerchantRepository;

@Service
public class MerchantDetailsService implements UserDetailsService {

    private final MerchantRepository merchantRepository;

    public MerchantDetailsService(
            MerchantRepository merchantRepository) {

        this.merchantRepository = merchantRepository;
    }

    @Override
    public UserDetails loadUserByUsername(
            String email)
            throws UsernameNotFoundException {

        Merchant merchant = merchantRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Merchant not found"));

        return new MerchantDetails(merchant);
    }
}