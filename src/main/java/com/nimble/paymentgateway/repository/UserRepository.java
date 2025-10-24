package com.nimble.paymentgateway.repository;

import com.nimble.paymentgateway.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByCpf(String cpf);
    Optional<User> findByEmail(String email);
    Optional<User> findByCpfOrEmail(String cpf, String email);
    boolean existsByCpf(String cpf);
    boolean existsByEmail(String email);
}