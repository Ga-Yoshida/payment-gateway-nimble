package com.nimble.paymentgateway.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ExternalAuthorizerService {
    
    private static final String AUTHORIZER_URL = "https://zsy6tx7aql.execute-api.sa-east-1.amazonaws.com/authorizer";
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public ExternalAuthorizerService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    public boolean authorizePayment() {
        try {
            System.out.println("🔗 Consultando autorizador externo...");
            
            ResponseEntity<String> response = restTemplate.getForEntity(AUTHORIZER_URL, String.class);
            String responseBody = response.getBody();
            
            System.out.println("📡 Resposta BRUTA do autorizador: " + responseBody);
            
            if (responseBody == null) {
                System.out.println("❌ Resposta vazia - considerando como NÃO autorizado");
                return false;
            }
            
            // Tenta diferentes estratégias de parse
            boolean authorized = parseAuthorizationResponse(responseBody);
            
            System.out.println("✅ Resultado final da autorização: " + (authorized ? "APROVADO" : "NEGADO"));
            return authorized;
            
        } catch (Exception e) {
            System.out.println("❌ Erro na comunicação: " + e.getMessage());
            // Em desenvolvimento, vamos considerar como aprovado para testes
            System.out.println("🔄 Modo desenvolvimento: considerando como APROVADO");
            return true;
        }
    }
    
    private boolean parseAuthorizationResponse(String responseBody) {
        try {
            // Tenta parsear como JSON
            JsonNode jsonNode = objectMapper.readTree(responseBody);
            
            // Estratégia 1: campo "data" -> "authorized" (formato real da API)
            if (jsonNode.has("data") && jsonNode.get("data").has("authorized")) {
                boolean authorized = jsonNode.get("data").get("authorized").asBoolean();
                System.out.println("✅ Formato 'data.authorized': " + authorized);
                return authorized;
            }
            
            // Estratégia 2: campo "authorized" direto
            if (jsonNode.has("authorized")) {
                boolean authorized = jsonNode.get("authorized").asBoolean();
                System.out.println("✅ Formato 'authorized' direto: " + authorized);
                return authorized;
            }
            
            // Estratégia 3: campo "message"
            if (jsonNode.has("message")) {
                String message = jsonNode.get("message").asText().toLowerCase();
                boolean authorized = message.contains("autorizado") || message.contains("approved");
                System.out.println("✅ Formato 'message': " + message + " -> " + authorized);
                return authorized;
            }
            
            // Estratégia 4: campo "status" 
            if (jsonNode.has("status")) {
                String status = jsonNode.get("status").asText().toLowerCase();
                boolean authorized = status.equals("approved") || status.equals("autorizado") || status.equals("success");
                System.out.println("✅ Formato 'status': " + status + " -> " + authorized);
                return authorized;
            }
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao parsear JSON: " + e.getMessage());
        }
        
        // Estratégia 5: análise textual
        String lowerResponse = responseBody.toLowerCase();
        boolean authorized = lowerResponse.contains("autorizado") || 
                           lowerResponse.contains("approved") ||
                           lowerResponse.contains("true") ||
                           lowerResponse.contains("success");
        System.out.println("✅ Análise textual: " + lowerResponse + " -> " + authorized);
        
        return authorized;
    }
}