package com.example.demo.service;

import com.example.demo.model.AuthPermission;
import com.example.demo.repository.AuthPermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthPermissionService {
    private final AuthPermissionRepository permissionRepo;

    public AuthPermission createIfNotExists(String name, String code) {
        return permissionRepo.findByCode(code)
                .orElseGet(() ->
                        permissionRepo.save(AuthPermission.builder()
                                .name(name)
                                .code(code)
                                .build()));
    }
}
