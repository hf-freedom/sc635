package com.lab.reservation.config;

import com.lab.reservation.entity.Equipment;
import com.lab.reservation.entity.User;
import com.lab.reservation.entity.enums.EquipmentStatus;
import com.lab.reservation.entity.enums.UserRole;
import com.lab.reservation.storage.InMemoryStorage;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final InMemoryStorage storage;

    public DataInitializer(InMemoryStorage storage) {
        this.storage = storage;
    }

    @Override
    public void run(String... args) {
        User admin = new User();
        admin.setId(storage.userIdGenerator.getAndIncrement());
        admin.setUsername("admin");
        admin.setEmail("admin@lab.com");
        admin.setRole(UserRole.ADMIN);
        admin.setCreatedAt(LocalDateTime.now());
        storage.users.put(admin.getId(), admin);

        User user1 = new User();
        user1.setId(storage.userIdGenerator.getAndIncrement());
        user1.setUsername("user1");
        user1.setEmail("user1@lab.com");
        user1.setRole(UserRole.USER);
        user1.setCreatedAt(LocalDateTime.now());
        storage.users.put(user1.getId(), user1);

        User user2 = new User();
        user2.setId(storage.userIdGenerator.getAndIncrement());
        user2.setUsername("user2");
        user2.setEmail("user2@lab.com");
        user2.setRole(UserRole.USER);
        user2.setCreatedAt(LocalDateTime.now());
        storage.users.put(user2.getId(), user2);

        Equipment eq1 = new Equipment();
        eq1.setId(storage.equipmentIdGenerator.getAndIncrement());
        eq1.setName("电子显微镜");
        eq1.setDescription("高分辨率电子显微镜");
        eq1.setStatus(EquipmentStatus.AVAILABLE);
        eq1.setValue(new BigDecimal("500000"));
        eq1.setIsHighValue(true);
        eq1.setCreatedAt(LocalDateTime.now());
        storage.equipments.put(eq1.getId(), eq1);

        Equipment eq2 = new Equipment();
        eq2.setId(storage.equipmentIdGenerator.getAndIncrement());
        eq2.setName("离心机");
        eq2.setDescription("高速离心机");
        eq2.setStatus(EquipmentStatus.AVAILABLE);
        eq2.setValue(new BigDecimal("50000"));
        eq2.setIsHighValue(false);
        eq2.setCreatedAt(LocalDateTime.now());
        storage.equipments.put(eq2.getId(), eq2);

        Equipment eq3 = new Equipment();
        eq3.setId(storage.equipmentIdGenerator.getAndIncrement());
        eq3.setName("PCR仪");
        eq3.setDescription("基因扩增仪");
        eq3.setStatus(EquipmentStatus.AVAILABLE);
        eq3.setValue(new BigDecimal("80000"));
        eq3.setIsHighValue(false);
        eq3.setCreatedAt(LocalDateTime.now());
        storage.equipments.put(eq3.getId(), eq3);
    }
}
