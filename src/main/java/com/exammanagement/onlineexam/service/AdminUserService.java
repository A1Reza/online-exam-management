package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.response.UserResponse;
import com.exammanagement.onlineexam.mapper.UserMapper;
import com.exammanagement.onlineexam.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true) //This operation only reads data.
    public List<UserResponse> getAllUsers() {

        return userRepository.findByUsernameNot("admin")
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }
}
