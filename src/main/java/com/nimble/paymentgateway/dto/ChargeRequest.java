package com.nimble.paymentgateway.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ChargeRequest {
    
    @NotBlank(message = "CPF do destinatário é obrigatório")
    private String recipientCpf;
    
    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
    private BigDecimal amount;
    
    @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
    private String description;

    // Getters e Setters
    public String getRecipientCpf() { return recipientCpf; }
    public void setRecipientCpf(String recipientCpf) { this.recipientCpf = recipientCpf; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}