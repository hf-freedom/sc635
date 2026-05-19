package com.lab.reservation.dto;

import lombok.Data;

@Data
public class ReservationRequest {
    private Long userId;
    private Long equipmentId;
    private String startTime;
    private String endTime;
}
