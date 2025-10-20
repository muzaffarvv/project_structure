package com.example.demo.security;

import com.example.demo.base.BaseModel;
import com.example.demo.model.User;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class RefreshToken extends BaseModel {

    @OneToOne
    @JoinColumn(
            name = "user_id", referencedColumnName = "id"
    )
    private User user;

    @Column(nullable = false, unique = true)
    private String token;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Tashkent")
    @Column(nullable = false)
    private Instant expiresDate;

}
