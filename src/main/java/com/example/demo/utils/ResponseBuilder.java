package com.example.demo.utils;

import com.example.demo.dto.AuthResponseDTO;
import com.example.demo.dto.OrderResponseDTO;
import com.example.demo.model.Order;
import com.example.demo.model.User;
import com.example.demo.security.RefreshToken;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.util.List;

@UtilityClass
public final class ResponseBuilder {

    public static AuthResponseDTO toDTO(User user, String accessToken, RefreshToken refreshToken) {
        return AuthResponseDTO.builder()
                .user(AuthResponseDTO.UserInfo.builder()
                        .id(user.getId())
                        .fullName(user.getFullName())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .createdAt(user.getCreatedAt())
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

    public static OrderResponseDTO fromOrder(Order order) {
        return OrderResponseDTO.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO)
                .paidAmount(order.getPaidAmount() != null ? order.getPaidAmount() : BigDecimal.ZERO)
                .items(order.getItems() != null ? order.getItems().stream().map(item ->
                        OrderResponseDTO.OrderItemDTO.builder()
                                .productId(item.getProduct().getId())
                                .quantity(item.getQuantity())
                                .price(item.getUnitPrice())
                                .totalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                                .build()
                ).toList() : List.of())
                .build();
    }
}
