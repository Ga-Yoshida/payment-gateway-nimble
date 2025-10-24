package com.nimble.paymentgateway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CreditCardPaymentRequest {
    
    @NotBlank(message = "Número do cartão é obrigatório")
    @Size(min = 13, max = 19, message = "Número do cartão deve ter entre 13 e 19 dígitos")
    private String cardNumber;
    
    @NotBlank(message = "Data de expiração é obrigatória")
    @Size(min = 5, max = 7, message = "Data de expiração deve estar no formato MM/AAAA")
    private String expirationDate;
    
    @NotBlank(message = "CVV é obrigatório")
    @Size(min = 3, max = 4, message = "CVV deve ter 3 ou 4 dígitos")
    private String cvv;
    
    @NotNull(message = "Valor é obrigatório")
    private BigDecimal amount;

    // Getters e Setters
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public String getExpirationDate() { return expirationDate; }
    public void setExpirationDate(String expirationDate) { this.expirationDate = expirationDate; }
    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}