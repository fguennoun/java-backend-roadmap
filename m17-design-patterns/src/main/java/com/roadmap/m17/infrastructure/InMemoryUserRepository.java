package com.roadmap.m17.infrastructure;

import com.roadmap.m17.application.RegisterUser;
import com.roadmap.m17.domain.User;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** C200 outbound adapter implements the application port using in-memory storage. */
public final class InMemoryUserRepository implements RegisterUser.UserRepository {
    private final Map<Long, User> users = new HashMap<>();
    private final AtomicLong ids = new AtomicLong();
    public User save(User user) { User stored = new User(ids.incrementAndGet(), user.name()); users.put(stored.id(), stored); return stored; }
    public Optional<User> findById(long id) { return Optional.ofNullable(users.get(id)); }
}
