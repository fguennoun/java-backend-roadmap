package com.roadmap.m17.domain;

/** C200 domain entity has no dependency on persistence or delivery details. */
public record User(long id, String name) {
    public User { if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required"); }
}
