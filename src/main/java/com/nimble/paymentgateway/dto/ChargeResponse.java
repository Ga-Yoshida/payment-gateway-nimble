package com.nimble.paymentgateway.dto;

import com.nimble.paymentgateway.entity.ChargeStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ChargeResponse {
    private Long id;
    private String originatorName;
    private String recipientName;
    private BigDecimal amount;
    private String description;
    private ChargeStatus status;
    private LocalDateTime createdAt;

    public ChargeResponse(Long id, String originatorName, String recipientName, BigDecimal amount, 
                         String description, ChargeStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.originatorName = originatorName;
        this.recipientName = recipientName;
        this.amount = amount;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters
    public Long getId() { return id; }
    public String getOriginatorName() { return originatorName; }
    public String getRecipientName() { return recipientName; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public ChargeStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}