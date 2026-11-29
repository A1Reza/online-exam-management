package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.RegisterUserRequest;
import com.exammanagement.onlineexam.dto.response.UserResponse;
import com.exammanagement.onlineexam.entity.Role;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.mapper.UserMapper;
import com.exammanagement.onlineexam.repository.UserRepository;
import com.exammanagement.onlineexam.service.UserRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserRegistrationServiceImpl implements UserRegistrationService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse register(RegisterUserRequest request) {

        if (request.role() != Role.STUDENT
                && request.role() != Role.TEACHER) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only STUDENT and TEACHER roles can register"
            );
        }

        if (userRepository.existsByUsername(request.username())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        String encodedPassword =
                passwordEncoder.encode(request.password());

        User user = userMapper.toEntity(
                request,
                encodedPassword
        );

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }
}
