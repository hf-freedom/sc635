package com.lab.reservation.entity;

import com.lab.reservation.entity.enums.EquipmentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Equipment {
    private Long id;
    private String name;
    private String description;
    private EquipmentStatus status;
    private BigDecimal value;
    private Boolean isHighValue;
    private LocalDateTime faultReportedAt;
    private LocalDateTime repairedAt;
    private Long totalUsageMinutes = 0L;
    private LocalDateTime createdAt;
}
