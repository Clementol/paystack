package com.codingshuttle.paystack.merchant.service.impl;

import com.codingshuttle.paystack.common.enums.MerchantStatus;
import com.codingshuttle.paystack.common.enums.UserRole;
import com.codingshuttle.paystack.common.exception.DuplicateResourceException;
import com.codingshuttle.paystack.common.exception.ResourceNotFoundException;
import com.codingshuttle.paystack.merchant.dto.request.LoginRequest;
import com.codingshuttle.paystack.merchant.dto.request.MerchantSignupRequest;
import com.codingshuttle.paystack.merchant.dto.response.LoginResponse;
import com.codingshuttle.paystack.merchant.dto.response.MerchantResponse;
import com.codingshuttle.paystack.merchant.entity.AppUser;
import com.codingshuttle.paystack.merchant.entity.Merchant;
import com.codingshuttle.paystack.merchant.mapper.MerchantMapper;
import com.codingshuttle.paystack.merchant.repository.AppUserRepository;
import com.codingshuttle.paystack.merchant.repository.MerchantRepository;
import com.codingshuttle.paystack.merchant.security.JwtUtil;
import com.codingshuttle.paystack.merchant.service.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository  appUserRepository;
    private final MerchantRepository merchantRepository;
    private final MerchantMapper  merchantMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public MerchantResponse signup(MerchantSignupRequest request) {
        if (merchantRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("DUPLICATE_MERCHANT_EMAIL", "Merchant with email already exists: "+request.email());
        }

//        Merchant merchant = Merchant.builder()
//                .businessName(request.businessName())
//                .businessType(request.businessType())
//                .name(request.name())
//                .email(request.email())
//                .status(MerchantStatus.PENDING_KYC)
//                .build();
        Merchant merchant = merchantMapper.toEntityFromSignUpRequest(request);
        merchant.setStatus(MerchantStatus.PENDING_KYC);

        merchant = merchantRepository.save(merchant);

        AppUser appUser = AppUser.builder()
                .email(request.email())
                .merchant(merchant)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(UserRole.OWNER)
                .build();
        appUserRepository.save(appUser);

        return merchantMapper.toMerchantResponse(merchant);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
       authenticationManager.authenticate(
               new UsernamePasswordAuthenticationToken(request.email(), request.password())
       );
       AppUser appUser = appUserRepository.findByEmail(request.email())
               .orElseThrow(() -> new ResourceNotFoundException("User", request.email()));

       String token = jwtUtil.generateAccessToken(request.email(), appUser.getMerchant().getId(), appUser.getRole().name());

       return new LoginResponse(token);
    }
}



















