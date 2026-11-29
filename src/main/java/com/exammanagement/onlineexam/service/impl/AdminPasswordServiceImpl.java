package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.ChangeAdminPasswordRequest;
import com.exammanagement.onlineexam.entity.Role;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.repository.UserRepository;
import com.exammanagement.onlineexam.service.AdminPasswordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AdminPasswordServiceImpl implements AdminPasswordService {

    private static final String ADMIN_USERNAME = "admin";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void changePassword(
            String authenticatedUsername,
            ChangeAdminPasswordRequest request
    ) {

        if (!ADMIN_USERNAME.equals(authenticatedUsername)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the administrator can change this password"
            );
        }

        User admin = userRepository.findByUsername(
                authenticatedUsername
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Administrator account not found"
        ));

        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        if (!passwordEncoder.matches(
                request.currentPassword(),
                admin.getPasswordHash()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect"
            );
        }

        if (passwordEncoder.matches(
                request.newPassword(),
                admin.getPasswordHash()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from current password"
            );
        }

        admin.setPasswordHash(
                passwordEncoder.encode(request.newPassword())
        );

        userRepository.save(admin);
    }
}
