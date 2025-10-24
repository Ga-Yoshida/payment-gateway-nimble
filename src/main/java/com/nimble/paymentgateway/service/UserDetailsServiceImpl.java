package com.nimble.paymentgateway.service;

import com.nimble.paymentgateway.entity.User;
import com.nimble.paymentgateway.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    private final UserRepository userRepository;
    
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByCpfOrEmail(username, username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + username));
        
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getCpf()) // Usamos CPF como username
                .password(user.getPassword())
                .authorities("USER")
                .build();
    }
    
    // Método auxiliar para obter ID do usuário
    public Long getUserIdByCpf(String cpf) {
        User user = userRepository.findByCpf(cpf)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + cpf));
        return user.getId();
    }
}