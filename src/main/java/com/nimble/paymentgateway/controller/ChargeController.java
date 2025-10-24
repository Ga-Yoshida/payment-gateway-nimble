package com.nimble.paymentgateway.controller;

import com.nimble.paymentgateway.dto.ChargeRequest;
import com.nimble.paymentgateway.dto.ChargeResponse;
import com.nimble.paymentgateway.entity.ChargeStatus;
import com.nimble.paymentgateway.service.ChargeService;
import com.nimble.paymentgateway.service.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/charges")
public class ChargeController {
    
    private final ChargeService chargeService;
    private final UserDetailsServiceImpl userDetailsService;
    
    public ChargeController(ChargeService chargeService, UserDetailsServiceImpl userDetailsService) {
        this.chargeService = chargeService;
        this.userDetailsService = userDetailsService;
    }
    
    @PostMapping
    public ResponseEntity<?> createCharge(
            @Valid @RequestBody ChargeRequest chargeRequest,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String userCpf = userDetails.getUsername();
            Long userId = getUserIdFromCpf(userCpf);
            
            ChargeResponse chargeResponse = chargeService.createCharge(userId, chargeRequest);
            return ResponseEntity.ok(chargeResponse);
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/sent")
    public ResponseEntity<?> getSentCharges(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) ChargeStatus status) {
        
        try {
            String userCpf = userDetails.getUsername();
            Long userId = getUserIdFromCpf(userCpf);
            
            List<ChargeResponse> charges = chargeService.getChargesByOriginator(userId, status);
            return ResponseEntity.ok(charges);
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/received")
    public ResponseEntity<?> getReceivedCharges(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) ChargeStatus status) {
        
        try {
            String userCpf = userDetails.getUsername();
            Long userId = getUserIdFromCpf(userCpf);
            
            List<ChargeResponse> charges = chargeService.getChargesByRecipient(userId, status);
            return ResponseEntity.ok(charges);
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/{chargeId}/cancel")
    public ResponseEntity<?> cancelCharge(
            @PathVariable Long chargeId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String userCpf = userDetails.getUsername();
            Long userId = getUserIdFromCpf(userCpf);
            
            ChargeResponse chargeResponse = chargeService.cancelCharge(userId, chargeId);
            return ResponseEntity.ok(chargeResponse);
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    private Long getUserIdFromCpf(String cpf) {
        return userDetailsService.getUserIdByCpf(cpf);
    }
}