package com.lab.reservation.service;

import com.lab.reservation.dto.ReservationRequest;
import com.lab.reservation.entity.Equipment;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.entity.User;
import com.lab.reservation.entity.enums.EquipmentStatus;
import com.lab.reservation.entity.enums.ReservationStatus;
import com.lab.reservation.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private static final long APPROVAL_THRESHOLD_HOURS = 4;
    private static final int VIOLATION_THRESHOLD = 3;

    private final InMemoryStorage storage;
    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public ReservationService(InMemoryStorage storage) {
        this.storage = storage;
    }

    public Reservation createReservation(ReservationRequest request) {
        User user = storage.users.get(request.getUserId());
        Equipment equipment = storage.equipments.get(request.getEquipmentId());

        if (user == null || equipment == null) {
            throw new RuntimeException("用户或设备不存在");
        }

        if (equipment.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new RuntimeException("设备当前不可用");
        }

        if (user.getRestricted() && equipment.getIsHighValue()) {
            throw new RuntimeException("您因违规被限制预约高价值设备");
        }

        LocalDateTime startTime = LocalDateTime.parse(request.getStartTime(), formatter);
        LocalDateTime endTime = LocalDateTime.parse(request.getEndTime(), formatter);

        if (!isEquipmentAvailable(equipment.getId(), startTime, endTime)) {
            throw new RuntimeException("该时间段已被预约");
        }

        long hours = Duration.between(startTime, endTime).toHours();
        boolean needsApproval = hours >= APPROVAL_THRESHOLD_HOURS;

        Reservation reservation = new Reservation();
        reservation.setId(storage.reservationIdGenerator.getAndIncrement());
        reservation.setUserId(user.getId());
        reservation.setEquipmentId(equipment.getId());
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setStatus(needsApproval ? ReservationStatus.PENDING_APPROVAL : ReservationStatus.APPROVED);
        reservation.setCreatedAt(LocalDateTime.now());

        storage.reservations.put(reservation.getId(), reservation);
        return reservation;
    }

    private boolean isEquipmentAvailable(Long equipmentId, LocalDateTime startTime, LocalDateTime endTime) {
        return storage.reservations.values().stream()
                .filter(r -> r.getEquipmentId().equals(equipmentId))
                .filter(r -> r.getStatus() == ReservationStatus.APPROVED || r.getStatus() == ReservationStatus.PENDING_APPROVAL)
                .noneMatch(r -> isTimeOverlap(r.getStartTime(), r.getEndTime(), startTime, endTime));
    }

    private boolean isTimeOverlap(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        return !start1.isAfter(end2) && !end1.isBefore(start2);
    }

    public Reservation cancelReservation(Long reservationId, String reason) {
        Reservation reservation = storage.reservations.get(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancelReason(reason);

        notifyWaitlist(reservation.getEquipmentId(), reservation.getStartTime(), reservation.getEndTime());
        return reservation;
    }

    private void notifyWaitlist(Long equipmentId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Reservation> waitlist = storage.reservations.values().stream()
                .filter(r -> r.getEquipmentId().equals(equipmentId))
                .filter(r -> r.getStatus() == ReservationStatus.WAITLIST)
                .sorted(Comparator.comparing(Reservation::getCreatedAt))
                .collect(Collectors.toList());

        for (Reservation r : waitlist) {
            if (isEquipmentAvailable(equipmentId, r.getStartTime(), r.getEndTime())) {
                r.setStatus(ReservationStatus.APPROVED);
                storage.notifications.add("用户" + r.getUserId() + "的候补预约已确认，预约ID: " + r.getId());
                break;
            }
        }
    }

    public Reservation confirmSafety(Long reservationId) {
        Reservation reservation = storage.reservations.get(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        reservation.setSafetyConfirmed(true);
        return reservation;
    }

    public Reservation approveReservation(Long reservationId, boolean approved) {
        Reservation reservation = storage.reservations.get(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        reservation.setStatus(approved ? ReservationStatus.APPROVED : ReservationStatus.REJECTED);
        return reservation;
    }

    public void recordViolation(Long userId) {
        User user = storage.users.get(userId);
        if (user != null) {
            user.setViolationCount(user.getViolationCount() + 1);
            if (user.getViolationCount() >= VIOLATION_THRESHOLD) {
                user.setRestricted(true);
            }
        }
    }

    public List<Reservation> getOverdueReservations() {
        LocalDateTime now = LocalDateTime.now();
        return storage.reservations.values().stream()
                .filter(r -> r.getStatus() == ReservationStatus.APPROVED)
                .filter(r -> r.getEndTime().isBefore(now))
                .filter(r -> !r.getIsOverdue())
                .collect(Collectors.toList());
    }

    public void markOverdue(Long reservationId) {
        Reservation reservation = storage.reservations.get(reservationId);
        if (reservation != null) {
            reservation.setIsOverdue(true);
        }
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(storage.reservations.values());
    }

    public List<String> getNotifications() {
        return new ArrayList<>(storage.notifications);
    }
}
