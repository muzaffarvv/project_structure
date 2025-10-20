package com.example.demo.service;

import com.example.demo.dto.AuthResponseDTO;
import com.example.demo.model.User;
import com.example.demo.security.RefreshToken;
import org.springframework.stereotype.Component;

@Component
public class AuthResponseMapper {

    public AuthResponseDTO toDTO(User user, String accessToken, RefreshToken refreshToken) {
        return AuthResponseDTO.builder()
                .user(AuthResponseDTO.UserInfo.builder()
                        .id(user.getId())
                        .fullName(user.getFullName())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .roles(
                                user.getRoles().stream()
                                        .map(role -> AuthResponseDTO.RoleInfo.builder()
                                                .name(role.getName())
                                                .code(role.getCode())
                                                .build()
                                        ).toList()
                        )
                        .build()
                )
                .tokens(AuthResponseDTO.TokenInfo.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken.getToken())
                        .expiryTime(refreshToken.getExpiresDate())
                        .build())
                .build();
    }
}

