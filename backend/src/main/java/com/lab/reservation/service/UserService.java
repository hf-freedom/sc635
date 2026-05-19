package com.lab.reservation.service;

import com.lab.reservation.entity.User;
import com.lab.reservation.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final InMemoryStorage storage;

    public UserService(InMemoryStorage storage) {
        this.storage = storage;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(storage.users.values());
    }

    public User getUserById(Long id) {
        return storage.users.get(id);
    }
}
