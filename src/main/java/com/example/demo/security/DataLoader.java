package com.example.demo.security;

import com.example.demo.model.AuthPermission;
import com.example.demo.service.AuthPermissionService;
import com.example.demo.service.AuthRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Log4j2
public class DataLoader implements CommandLineRunner {

    private final AuthRoleService authRoleService;
    private final AuthPermissionService authPermissionService;

    @Override
    public void run(String... args) {

        AuthPermission readOwn = authPermissionService.createIfNotExists("Read own profile", "USER_READ_SELF");
        AuthPermission readAll = authPermissionService.createIfNotExists("Read all users", "USER_READ_ALL");

        AuthPermission create = authPermissionService.createIfNotExists("Create user", "USER_CREATE");
        AuthPermission update = authPermissionService.createIfNotExists("Update user", "USER_UPDATE");
        AuthPermission delete = authPermissionService.createIfNotExists("Delete user", "USER_DELETE");
        AuthPermission block = authPermissionService.createIfNotExists("Block user", "USER_BLOCK");

        AuthPermission roleChange = authPermissionService.createIfNotExists("Change user role", "ROLE_CHANGE");
        AuthPermission fileUpload = authPermissionService.createIfNotExists("Upload files", "FILE_UPLOAD");

        authRoleService.createIfNotExists(
                "ADMIN",
                "ROLE_ADMIN",
                Set.of(readAll, create, update, delete, block, roleChange, fileUpload)
        );

        authRoleService.createIfNotExists(
                "USER",
                "ROLE_USER",
                Set.of(readOwn, update, fileUpload)
        );

        log.info("Default roles & permissions loaded");
    }

}
