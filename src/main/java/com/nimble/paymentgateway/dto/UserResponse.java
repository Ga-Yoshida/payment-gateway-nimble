package com.nimble.paymentgateway.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class UserResponse {
    private Long id;
    private String name;
    private String cpf;
    private String email;
    private BigDecimal balance;
    private LocalDateTime createdAt;

    // Construtor
    public UserResponse(Long id, String name, String cpf, String email, BigDecimal balance, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.cpf = cpf;
        this.email = email;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCpf() { return cpf; }
    public String getEmail() { return email; }
    public BigDecimal getBalance() { return balance; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}