package com.example.demo.repository;

import com.example.demo.model.AuthPermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthPermissionRepository extends JpaRepository<AuthPermission, String> {
    Optional<AuthPermission> findByCode(String code);
}
