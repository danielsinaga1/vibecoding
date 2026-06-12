package com.enterprise.auth.repository;

import com.enterprise.auth.entity.User;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory user store. Data lives only for the lifetime of the application
 * process and is lost on restart.
 */
@Repository
public class UserRepository {

    private final Map<String, User> usersByEmail = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();

    public User save(User user) {
        if (user.getId() == null) {
            user.setId(idSequence.incrementAndGet());
            user.setCreatedAt(LocalDateTime.now());
        }
        usersByEmail.put(user.getEmail(), user);
        return user;
    }

    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(usersByEmail.get(email));
    }

    public boolean existsByEmail(String email) {
        return usersByEmail.containsKey(email);
    }

    public void deleteAll() {
        usersByEmail.clear();
    }
}
