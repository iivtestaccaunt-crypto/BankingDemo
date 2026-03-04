package com.example.bankingdemo.config;
import com.example.bankingdemo.Entity.Token;
import com.example.bankingdemo.Entity.User;
import com.example.bankingdemo.enums.TokenType;
import com.example.bankingdemo.repository.TokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TokenService {

    @Autowired
    private TokenRepository tokenRepository;

    public void revokeAllUserTokens(User user) {
        List<Token> validUserTokens = tokenRepository.findByUser_IdAndRevokedFalseAndExpiredFalse(user.getId());
        if (validUserTokens.isEmpty()) return;
        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
    }

    public void saveUserToken(User user, String jwtToken) {
        var token = Token.builder()
                .user(user)
                .token(jwtToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .build();
        tokenRepository.save(token);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        return tokenRepository.findByToken(token)
                .map(t -> !t.isExpired() && !t.isRevoked() && t.getUser().getEmail().equals(userDetails.getUsername()))
                .orElse(false);
    }
}
