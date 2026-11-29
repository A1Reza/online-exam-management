package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.UpdateUserRequest;
import com.exammanagement.onlineexam.dto.request.UserFilterRequest;
import com.exammanagement.onlineexam.dto.response.UserResponse;
import com.exammanagement.onlineexam.entity.Role;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.entity.UserStatus;
import com.exammanagement.onlineexam.mapper.UserMapper;
import com.exammanagement.onlineexam.repository.UserRepository;
import com.exammanagement.onlineexam.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(UserFilterRequest filter) {

        if (filter.role() == Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only STUDENT and TEACHER roles can be searched"
            );
        }

        List<Role> roles = filter.role() == null
                ? List.of(Role.STUDENT, Role.TEACHER)
                : List.of(filter.role());

        String firstName = filter.firstName() == null
                ? ""
                : filter.firstName().trim();

        String lastName = filter.lastName() == null
                ? ""
                : filter.lastName().trim();

        return userRepository
                .findByRoleInAndFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase(
                        roles,
                        firstName,
                        lastName
                )
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserResponse approveUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (user.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator account cannot be modified"
            );
        }

        if (user.getStatus() != UserStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only PENDING users can be approved"
            );
        }

        user.setStatus(UserStatus.APPROVED);

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse rejectUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (user.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator account cannot be modified"
            );
        }

        if (user.getStatus() != UserStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only PENDING users can be rejected"
            );
        }

        user.setStatus(UserStatus.REJECTED);

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse updateUser(
            Long userId,
            UpdateUserRequest request
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (user.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator account cannot be modified"
            );
        }

        if (request.role() == Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only STUDENT and TEACHER roles are allowed"
            );
        }

        boolean usernameExists = userRepository
                .findByUsername(request.username())
                .filter(existingUser ->
                        !existingUser.getId().equals(userId))
                .isPresent();

        if (usernameExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        userMapper.updateEntity(request, user);

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }
}
