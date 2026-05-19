package com.lab.reservation.entity;

import com.lab.reservation.entity.enums.UserRole;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String username;
    private String email;
    private UserRole role;
    private Integer violationCount = 0;
    private Boolean restricted = false;
    private LocalDateTime createdAt;
}
