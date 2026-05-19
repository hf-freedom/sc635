package com.lab.reservation.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FaultReport {
    private Long id;
    private Long equipmentId;
    private Long reporterId;
    private String description;
    private Boolean resolved = false;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
}
