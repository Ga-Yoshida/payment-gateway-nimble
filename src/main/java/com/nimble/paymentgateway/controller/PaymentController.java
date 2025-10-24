package com.nimble.paymentgateway.controller;

import com.nimble.paymentgateway.dto.DepositRequest;
import com.nimble.paymentgateway.service.ChargeService;
import com.nimble.paymentgateway.service.UserService;
import com.nimble.paymentgateway.service.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.nimble.paymentgateway.dto.CreditCardPaymentRequest;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    private final UserService userService;
    private final ChargeService chargeService;
    private final UserDetailsServiceImpl userDetailsService;
    
    public PaymentController(UserService userService, ChargeService chargeService, UserDetailsServiceImpl userDetailsService) {
        this.userService = userService;
        this.chargeService = chargeService;
        this.userDetailsService = userDetailsService;
    }
    
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(
            @Valid @RequestBody DepositRequest depositRequest,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String userCpf = userDetails.getUsername();
            Long userId = getUserIdFromCpf(userCpf);
            
            var userResponse = userService.deposit(userId, depositRequest.getAmount());
            return ResponseEntity.ok(userResponse);
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/pay-with-balance/{chargeId}")
    public ResponseEntity<?> payWithBalance(
            @PathVariable Long chargeId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String userCpf = userDetails.getUsername();
            Long userId = getUserIdFromCpf(userCpf);
            
            var chargeResponse = chargeService.payWithBalance(userId, chargeId);
            return ResponseEntity.ok(chargeResponse);
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/pay-with-credit-card/{chargeId}")
    public ResponseEntity<?> payWithCreditCard(
            @PathVariable Long chargeId,
            @Valid @RequestBody CreditCardPaymentRequest paymentRequest,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String userCpf = userDetails.getUsername();
            Long userId = getUserIdFromCpf(userCpf);
            
            var chargeResponse = chargeService.payWithCreditCard(userId, chargeId, paymentRequest);
            return ResponseEntity.ok(chargeResponse);
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    private Long getUserIdFromCpf(String cpf) {
        return userDetailsService.getUserIdByCpf(cpf);
    }
}