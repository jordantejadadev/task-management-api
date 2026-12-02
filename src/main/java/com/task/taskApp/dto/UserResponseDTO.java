package com.task.taskApp.dto;

import com.task.taskApp.enums.Role;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserResponseDTO {

    private Long id;
    private String username;
    private Role role;
    private LocalDateTime createdAt;
}