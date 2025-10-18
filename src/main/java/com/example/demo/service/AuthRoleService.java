package com.example.demo.service;

import com.example.demo.exceptions.RoleNotFoundException;
import com.example.demo.model.AuthPermission;
import com.example.demo.model.AuthRole;
import com.example.demo.repository.AuthRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthRoleService {
    private final AuthRoleRepository roleRepo;

    public void createIfNotExists(String name, String code, Set<AuthPermission> permissions) {
        roleRepo.findByCode(code)
                .orElseGet(() ->
                        roleRepo.save(AuthRole.builder()
                                .code(code)
                                .name(name)
                                .permissions(permissions)
                                .build()));
    }

    public AuthRole getByCode(String code) {
        return roleRepo.findByCode(code)
                .orElseThrow(() -> new RoleNotFoundException("Role not found: " + code));
    }
}
