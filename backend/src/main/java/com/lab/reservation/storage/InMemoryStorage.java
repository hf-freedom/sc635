package com.lab.reservation.storage;

import com.lab.reservation.entity.Equipment;
import com.lab.reservation.entity.FaultReport;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.entity.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {
    public final Map<Long, User> users = new ConcurrentHashMap<>();
    public final Map<Long, Equipment> equipments = new ConcurrentHashMap<>();
    public final Map<Long, Reservation> reservations = new ConcurrentHashMap<>();
    public final Map<Long, FaultReport> faultReports = new ConcurrentHashMap<>();
    public final List<String> notifications = new ArrayList<>();

    public final AtomicLong userIdGenerator = new AtomicLong(1);
    public final AtomicLong equipmentIdGenerator = new AtomicLong(1);
    public final AtomicLong reservationIdGenerator = new AtomicLong(1);
    public final AtomicLong faultReportIdGenerator = new AtomicLong(1);
}
