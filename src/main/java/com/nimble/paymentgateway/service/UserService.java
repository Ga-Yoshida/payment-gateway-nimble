package com.nimble.paymentgateway.service;

import com.nimble.paymentgateway.dto.UserRequest;
import com.nimble.paymentgateway.dto.UserResponse;
import com.nimble.paymentgateway.entity.User;
import com.nimble.paymentgateway.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;  // ← ADICIONE ESTE IMPORT
import java.time.LocalDateTime;

import java.time.LocalDateTime;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public UserResponse register(UserRequest userRequest) {
        // Verifica se CPF já existe
        if (userRepository.existsByCpf(userRequest.getCpf())) {
            throw new RuntimeException("CPF já cadastrado");
        }
        
        // Verifica se Email já existe
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new RuntimeException("Email já cadastrado");
        }
        
        // Cria o usuário
        User user = new User();
        user.setName(userRequest.getName());
        user.setCpf(userRequest.getCpf());
        user.setEmail(userRequest.getEmail());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        
        User savedUser = userRepository.save(user);
        
        return new UserResponse(
            savedUser.getId(),
            savedUser.getName(),
            savedUser.getCpf(),
            savedUser.getEmail(),
            savedUser.getBalance(),
            savedUser.getCreatedAt()
        );
    }
    public UserResponse deposit(Long userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Valor do depósito deve ser maior que zero");
        }
        
        user.deposit(amount);
        User updatedUser = userRepository.save(user);
        
        return new UserResponse(
            updatedUser.getId(),
            updatedUser.getName(),
            updatedUser.getCpf(),
            updatedUser.getEmail(),
            updatedUser.getBalance(),
            updatedUser.getCreatedAt()
        );
    }
}