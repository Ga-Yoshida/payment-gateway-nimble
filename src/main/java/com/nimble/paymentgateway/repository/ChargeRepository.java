package com.nimble.paymentgateway.repository;

import com.nimble.paymentgateway.entity.Charge;
import com.nimble.paymentgateway.entity.ChargeStatus;
import com.nimble.paymentgateway.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChargeRepository extends JpaRepository<Charge, Long> {
    
    // Cobranças onde o usuário é o originador (criou a cobrança)
    List<Charge> findByOriginatorAndStatus(User originator, ChargeStatus status);
    List<Charge> findByOriginator(User originator);
    
    // Cobranças onde o usuário é o destinatário (recebeu a cobrança)
    List<Charge> findByRecipientAndStatus(User recipient, ChargeStatus status);
    List<Charge> findByRecipient(User recipient);
    
    // Buscar cobranças por status
    List<Charge> findByStatus(ChargeStatus status);
}