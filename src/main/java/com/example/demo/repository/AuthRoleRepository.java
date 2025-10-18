package com.example.demo.repository;

import com.example.demo.model.AuthRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthRoleRepository extends JpaRepository<AuthRole, String> {
    Optional<AuthRole> findByCode(String code);

}
