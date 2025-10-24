package com.nimble.paymentgateway.service;

import com.nimble.paymentgateway.dto.ChargeRequest;
import com.nimble.paymentgateway.dto.ChargeResponse;
import com.nimble.paymentgateway.dto.CreditCardPaymentRequest;
import com.nimble.paymentgateway.entity.Charge;
import com.nimble.paymentgateway.entity.ChargeStatus;
import com.nimble.paymentgateway.entity.User;
import com.nimble.paymentgateway.repository.ChargeRepository;
import com.nimble.paymentgateway.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChargeService {
    
    private final ChargeRepository chargeRepository;
    private final UserRepository userRepository;
    private final ExternalAuthorizerService authorizerService;
    
    public ChargeService(ChargeRepository chargeRepository, UserRepository userRepository, 
                        ExternalAuthorizerService authorizerService) {
        this.chargeRepository = chargeRepository;
        this.userRepository = userRepository;
        this.authorizerService = authorizerService;
    }
    
    public ChargeResponse createCharge(Long originatorId, ChargeRequest chargeRequest) {
        User originator = userRepository.findById(originatorId)
                .orElseThrow(() -> new RuntimeException("Usuário originador não encontrado"));
        
        User recipient = userRepository.findByCpf(chargeRequest.getRecipientCpf())
                .orElseThrow(() -> new RuntimeException("Destinatário não encontrado"));
        
        // Validações
        if (originator.getId().equals(recipient.getId())) {
            throw new RuntimeException("Não é possível criar cobrança para si mesmo");
        }
        
        if (chargeRequest.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Valor da cobrança deve ser maior que zero");
        }
        
        // Cria a cobrança
        Charge charge = new Charge(originator, recipient, chargeRequest.getAmount(), chargeRequest.getDescription());
        Charge savedCharge = chargeRepository.save(charge);
        
        return convertToResponse(savedCharge);
    }
    
    public List<ChargeResponse> getChargesByOriginator(Long userId, ChargeStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        List<Charge> charges;
        if (status != null) {
            charges = chargeRepository.findByOriginatorAndStatus(user, status);
        } else {
            charges = chargeRepository.findByOriginator(user);
        }
        
        return charges.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<ChargeResponse> getChargesByRecipient(Long userId, ChargeStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        List<Charge> charges;
        if (status != null) {
            charges = chargeRepository.findByRecipientAndStatus(user, status);
        } else {
            charges = chargeRepository.findByRecipient(user);
        }
        
        return charges.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public ChargeResponse payWithBalance(Long userId, Long chargeId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        Charge charge = chargeRepository.findById(chargeId)
                .orElseThrow(() -> new RuntimeException("Cobrança não encontrada"));
        
        // Validações
        if (!charge.getRecipient().getId().equals(userId)) {
            throw new RuntimeException("Esta cobrança não é destinada a você");
        }
        
        if (!charge.isPending()) {
            throw new RuntimeException("Esta cobrança já foi paga ou cancelada");
        }
        
        if (!user.hasSufficientBalance(charge.getAmount())) {
            throw new RuntimeException("Saldo insuficiente para pagar a cobrança");
        }
        
        // Processa o pagamento
        user.withdraw(charge.getAmount());
        charge.getOriginator().deposit(charge.getAmount());
        charge.markAsPaid();
        
        // Salva as alterações
        userRepository.save(user);
        userRepository.save(charge.getOriginator());
        Charge updatedCharge = chargeRepository.save(charge);
        
        return convertToResponse(updatedCharge);
    }
    
    public ChargeResponse payWithCreditCard(Long userId, Long chargeId, CreditCardPaymentRequest paymentRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        Charge charge = chargeRepository.findById(chargeId)
                .orElseThrow(() -> new RuntimeException("Cobrança não encontrada"));
        
        // Validações
        if (!charge.getRecipient().getId().equals(userId)) {
            throw new RuntimeException("Esta cobrança não é destinada a você");
        }
        
        if (!charge.isPending()) {
            throw new RuntimeException("Esta cobrança já foi paga ou cancelada");
        }
        
        // Consulta o autorizador externo
        boolean isAuthorized = authorizerService.authorizePayment();
        
        if (!isAuthorized) {
            throw new RuntimeException("Pagamento não autorizado pelo emissor do cartão");
        }
        
        // Se autorizado, marca como paga
        charge.markAsPaid();
        Charge updatedCharge = chargeRepository.save(charge);
        
        return convertToResponse(updatedCharge);
    }
    public ChargeResponse cancelCharge(Long userId, Long chargeId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        Charge charge = chargeRepository.findById(chargeId)
                .orElseThrow(() -> new RuntimeException("Cobrança não encontrada"));
        
        // Validações
        if (!charge.getOriginator().getId().equals(userId)) {
            throw new RuntimeException("Apenas o originador pode cancelar esta cobrança");
        }
        
        if (charge.isCancelled()) {
            throw new RuntimeException("Esta cobrança já está cancelada");
        }
        
        if (charge.isPaid()) {
            // Cobrança paga - precisa fazer estorno
            return processRefund(charge);
        } else {
            // Cobrança pendente - apenas cancela
            charge.markAsCancelled();
            Charge updatedCharge = chargeRepository.save(charge);
            return convertToResponse(updatedCharge);
        }
    }

    private ChargeResponse processRefund(Charge charge) {
        // Para cobranças pagas com saldo: faz estorno
        if (charge.getRecipient().hasSufficientBalance(charge.getAmount())) {
            charge.getRecipient().withdraw(charge.getAmount());
            charge.getOriginator().deposit(charge.getAmount());
            charge.markAsCancelled();
            
            userRepository.save(charge.getRecipient());
            userRepository.save(charge.getOriginator());
            Charge updatedCharge = chargeRepository.save(charge);
            
            return convertToResponse(updatedCharge);
        } else {
            throw new RuntimeException("Destinatário não possui saldo suficiente para estorno");
        }
        
        
    }
    
    private ChargeResponse convertToResponse(Charge charge) {
        return new ChargeResponse(
            charge.getId(),
            charge.getOriginator().getName(),
            charge.getRecipient().getName(),
            charge.getAmount(),
            charge.getDescription(),
            charge.getStatus(),
            charge.getCreatedAt()
        );
    }
}