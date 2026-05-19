package com.lab.reservation.service;

import com.lab.reservation.entity.Equipment;
import com.lab.reservation.entity.FaultReport;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.entity.enums.EquipmentStatus;
import com.lab.reservation.entity.enums.ReservationStatus;
import com.lab.reservation.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EquipmentService {

    private final InMemoryStorage storage;

    public EquipmentService(InMemoryStorage storage) {
        this.storage = storage;
    }

    public List<Equipment> getAllEquipments() {
        return new ArrayList<>(storage.equipments.values());
    }

    public Equipment getEquipmentById(Long id) {
        return storage.equipments.get(id);
    }

    public FaultReport reportFault(Long equipmentId, Long reporterId, String description) {
        Equipment equipment = storage.equipments.get(equipmentId);
        if (equipment == null) {
            throw new RuntimeException("设备不存在");
        }

        equipment.setStatus(EquipmentStatus.FAULTY);
        equipment.setFaultReportedAt(LocalDateTime.now());

        storage.reservations.values().stream()
                .filter(r -> r.getEquipmentId().equals(equipmentId))
                .filter(r -> r.getStatus() == ReservationStatus.APPROVED || r.getStatus() == ReservationStatus.PENDING_APPROVAL)
                .forEach(r -> r.setStatus(ReservationStatus.CANCELLED));

        FaultReport report = new FaultReport();
        report.setId(storage.faultReportIdGenerator.getAndIncrement());
        report.setEquipmentId(equipmentId);
        report.setReporterId(reporterId);
        report.setDescription(description);
        report.setCreatedAt(LocalDateTime.now());
        storage.faultReports.put(report.getId(), report);

        return report;
    }

    public Equipment repairEquipment(Long equipmentId) {
        Equipment equipment = storage.equipments.get(equipmentId);
        if (equipment == null) {
            throw new RuntimeException("设备不存在");
        }

        equipment.setStatus(EquipmentStatus.AVAILABLE);
        equipment.setRepairedAt(LocalDateTime.now());

        storage.faultReports.values().stream()
                .filter(r -> r.getEquipmentId().equals(equipmentId))
                .filter(r -> !r.getResolved())
                .forEach(r -> {
                    r.setResolved(true);
                    r.setResolvedAt(LocalDateTime.now());
                });

        return equipment;
    }

    public List<FaultReport> getAllFaultReports() {
        return new ArrayList<>(storage.faultReports.values());
    }
}
