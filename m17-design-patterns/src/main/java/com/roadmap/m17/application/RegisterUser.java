package com.roadmap.m17.application;

import com.roadmap.m17.domain.User;
import java.util.Optional;

/** C200 application use case depends on an outbound port, not the database adapter. */
public final class RegisterUser {
    public interface UserRepository { User save(User user); Optional<User> findById(long id); }
    private final UserRepository repository;
    public RegisterUser(UserRepository repository) { this.repository = repository; }
    public User execute(String name) { return repository.save(new User(0, name)); }
}
