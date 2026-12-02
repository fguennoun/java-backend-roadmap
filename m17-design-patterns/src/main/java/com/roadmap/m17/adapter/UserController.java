package com.roadmap.m17.adapter;

import com.roadmap.m17.application.RegisterUser;
import com.roadmap.m17.domain.User;

/** C200 inbound adapter translates a simple request into an application use case call. */
public final class UserController {
    private final RegisterUser registerUser;
    public UserController(RegisterUser registerUser) { this.registerUser = registerUser; }
    public User postUser(String name) { return registerUser.execute(name); }
}
