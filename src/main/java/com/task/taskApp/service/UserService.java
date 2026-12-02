package com.task.taskApp.service;

import com.task.taskApp.dto.UserRequestDTO;
import com.task.taskApp.dto.UserResponseDTO;
import com.task.taskApp.entity.User;
import com.task.taskApp.enums.Role;
import com.task.taskApp.exception.BusinessException;
import com.task.taskApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDTO registerUser(UserRequestDTO request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("El usuario ya está registrado");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        //user.setRole(Role.ADMIN);

        User savedUser = userRepository.save(user);

        UserResponseDTO response = new UserResponseDTO();
        response.setId(savedUser.getId());
        response.setUsername(savedUser.getUsername());
        response.setRole(savedUser.getRole());
        response.setCreatedAt(savedUser.getCreatedAt());

        return response;
    }
}
