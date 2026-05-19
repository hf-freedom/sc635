package com.lab.reservation.entity;

import com.lab.reservation.entity.enums.ReservationStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Reservation {
    private Long id;
    private Long userId;
    private Long equipmentId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ReservationStatus status;
    private Boolean safetyConfirmed = false;
    private Boolean isOverdue = false;
    private String cancelReason;
    private LocalDateTime createdAt;
}
