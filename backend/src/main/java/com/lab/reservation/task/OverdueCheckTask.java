package com.lab.reservation.task;

import com.lab.reservation.entity.Reservation;
import com.lab.reservation.service.ReservationService;
import com.lab.reservation.storage.InMemoryStorage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OverdueCheckTask {

    private final ReservationService reservationService;
    private final InMemoryStorage storage;

    public OverdueCheckTask(ReservationService reservationService, InMemoryStorage storage) {
        this.reservationService = reservationService;
        this.storage = storage;
    }

    @Scheduled(fixedRate = 60000)
    public void checkOverdueReservations() {
        List<Reservation> overdueReservations = reservationService.getOverdueReservations();
        for (Reservation reservation : overdueReservations) {
            reservationService.markOverdue(reservation.getId());
            reservationService.recordViolation(reservation.getUserId());
            storage.notifications.add("预约ID " + reservation.getId() + " 已超时，用户" +
                    reservation.getUserId() + "已被记录违规");
        }
    }
}
