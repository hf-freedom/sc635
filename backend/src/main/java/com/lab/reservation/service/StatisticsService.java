package com.lab.reservation.service;

import com.lab.reservation.entity.Equipment;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.entity.enums.ReservationStatus;
import com.lab.reservation.storage.InMemoryStorage;
import lombok.Data;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    private final InMemoryStorage storage;

    public StatisticsService(InMemoryStorage storage) {
        this.storage = storage;
    }

    public StatisticsDTO getStatistics() {
        StatisticsDTO stats = new StatisticsDTO();

        List<Reservation> allReservations = new ArrayList<>(storage.reservations.values());
        long totalReservations = allReservations.size();
        long cancelledReservations = allReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CANCELLED)
                .count();
        stats.setCancellationRate(totalReservations > 0 ?
                (double) cancelledReservations / totalReservations * 100 : 0);

        long overdueCount = allReservations.stream()
                .filter(r -> r.getIsOverdue())
                .count();
        stats.setOverdueCount(overdueCount);

        long pendingApprovalCount = allReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING_APPROVAL)
                .count();
        stats.setPendingApprovalCount(pendingApprovalCount);

        Map<Long, Double> usageRates = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekAgo = now.minusWeeks(1);

        for (Equipment equipment : storage.equipments.values()) {
            long totalMinutes = allReservations.stream()
                    .filter(r -> r.getEquipmentId().equals(equipment.getId()))
                    .filter(r -> r.getStatus() == ReservationStatus.COMPLETED || r.getStatus() == ReservationStatus.APPROVED)
                    .filter(r -> r.getStartTime().isAfter(weekAgo))
                    .mapToLong(r -> Duration.between(r.getStartTime(), r.getEndTime()).toMinutes())
                    .sum();

            double usageRate = (double) totalMinutes / (7 * 24 * 60) * 100;
            usageRates.put(equipment.getId(), usageRate);
        }
        stats.setEquipmentUsageRates(usageRates);

        long totalFaultMinutes = storage.faultReports.values().stream()
                .filter(r -> r.getResolved() && r.getResolvedAt() != null)
                .mapToLong(r -> Duration.between(r.getCreatedAt(), r.getResolvedAt()).toMinutes())
                .sum();
        stats.setTotalFaultDurationMinutes(totalFaultMinutes);

        stats.setTotalReservations(totalReservations);
        stats.setTotalEquipments(storage.equipments.size());
        stats.setTotalUsers(storage.users.size());

        return stats;
    }

    @Data
    public static class StatisticsDTO {
        private double cancellationRate;
        private Map<Long, Double> equipmentUsageRates;
        private long totalFaultDurationMinutes;
        private long totalReservations;
        private long totalEquipments;
        private long totalUsers;
        private long overdueCount;
        private long pendingApprovalCount;
    }
}
