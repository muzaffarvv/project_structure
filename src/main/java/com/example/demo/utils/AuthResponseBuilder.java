package com.example.demo.utils;

import com.example.demo.dto.AuthResponseDTO;
import com.example.demo.model.User;
import com.example.demo.security.RefreshToken;
import lombok.experimental.UtilityClass;

@UtilityClass
public class AuthResponseBuilder {

    public AuthResponseDTO toDTO(User user, String accessToken, RefreshToken refreshToken) {
        return AuthResponseDTO.builder()
                .user(AuthResponseDTO.UserInfo.builder()
                        .id(user.getId())
                        .fullName(user.getFullName())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .createdAt(user.getCreated_at())
                        .createdBy(user.getCreatedBy() != null ? user.getCreatedBy().getId() : null)
                        .roles(user.getRoles().stream()
                                .map(role -> AuthResponseDTO.RoleInfo.builder()
                                        .name(role.getName())
                                        .code(role.getCode())
                                        .build())
                                .toList()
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
