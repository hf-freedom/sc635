package com.lab.reservation.controller;

import com.lab.reservation.dto.ReservationRequest;
import com.lab.reservation.entity.Equipment;
import com.lab.reservation.entity.FaultReport;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.entity.User;
import com.lab.reservation.service.EquipmentService;
import com.lab.reservation.service.ReservationService;
import com.lab.reservation.service.StatisticsService;
import com.lab.reservation.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3004")
public class ApiController {

    private final UserService userService;
    private final EquipmentService equipmentService;
    private final ReservationService reservationService;
    private final StatisticsService statisticsService;

    public ApiController(UserService userService, EquipmentService equipmentService,
                         ReservationService reservationService, StatisticsService statisticsService) {
        this.userService = userService;
        this.equipmentService = equipmentService;
        this.reservationService = reservationService;
        this.statisticsService = statisticsService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/equipments")
    public ResponseEntity<List<Equipment>> getEquipments() {
        return ResponseEntity.ok(equipmentService.getAllEquipments());
    }

    @GetMapping("/equipments/{id}")
    public ResponseEntity<Equipment> getEquipment(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.getEquipmentById(id));
    }

    @PostMapping("/reservations")
    public ResponseEntity<?> createReservation(@RequestBody ReservationRequest request) {
        try {
            Reservation reservation = reservationService.createReservation(request);
            return ResponseEntity.ok(reservation);
        } catch (RuntimeException e) {
            java.util.Map<String, String> errorMap = new java.util.HashMap<>();
            errorMap.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    @GetMapping("/reservations")
    public ResponseEntity<List<Reservation>> getReservations() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    @PutMapping("/reservations/{id}/cancel")
    public ResponseEntity<?> cancelReservation(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String reason = body.getOrDefault("reason", "无原因");
            Reservation reservation = reservationService.cancelReservation(id, reason);
            return ResponseEntity.ok(reservation);
        } catch (RuntimeException e) {
            java.util.Map<String, String> errorMap = new java.util.HashMap<>();
            errorMap.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    @PutMapping("/reservations/{id}/safety")
    public ResponseEntity<?> confirmSafety(@PathVariable Long id) {
        try {
            Reservation reservation = reservationService.confirmSafety(id);
            return ResponseEntity.ok(reservation);
        } catch (RuntimeException e) {
            java.util.Map<String, String> errorMap = new java.util.HashMap<>();
            errorMap.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    @PutMapping("/reservations/{id}/approve")
    public ResponseEntity<?> approveReservation(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        try {
            boolean approved = body.getOrDefault("approved", true);
            Reservation reservation = reservationService.approveReservation(id, approved);
            return ResponseEntity.ok(reservation);
        } catch (RuntimeException e) {
            java.util.Map<String, String> errorMap = new java.util.HashMap<>();
            errorMap.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    @PostMapping("/faults")
    public ResponseEntity<?> reportFault(@RequestBody Map<String, Object> body) {
        try {
            Long equipmentId = Long.valueOf(body.get("equipmentId").toString());
            Long reporterId = Long.valueOf(body.get("reporterId").toString());
            String description = body.getOrDefault("description", "").toString();
            FaultReport report = equipmentService.reportFault(equipmentId, reporterId, description);
            return ResponseEntity.ok(report);
        } catch (RuntimeException e) {
            java.util.Map<String, String> errorMap = new java.util.HashMap<>();
            errorMap.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    @PutMapping("/faults/equipment/{equipmentId}/repair")
    public ResponseEntity<?> repairEquipment(@PathVariable Long equipmentId) {
        try {
            Equipment equipment = equipmentService.repairEquipment(equipmentId);
            return ResponseEntity.ok(equipment);
        } catch (RuntimeException e) {
            java.util.Map<String, String> errorMap = new java.util.HashMap<>();
            errorMap.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    @GetMapping("/faults")
    public ResponseEntity<List<FaultReport>> getFaultReports() {
        return ResponseEntity.ok(equipmentService.getAllFaultReports());
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsService.StatisticsDTO> getStatistics() {
        return ResponseEntity.ok(statisticsService.getStatistics());
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<String>> getNotifications() {
        return ResponseEntity.ok(reservationService.getNotifications());
    }
}
