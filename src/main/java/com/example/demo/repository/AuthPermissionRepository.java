package com.example.demo.repository;

import com.example.demo.model.AuthPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthPermissionRepository extends JpaRepository<AuthPermission, String> {
    Optional<AuthPermission> findByCode(String code);
}
