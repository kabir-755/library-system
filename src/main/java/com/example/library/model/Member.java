package com.example.library.model;

public class Member {
    private int id;
    private final String name;

    public Member(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return "#" + id + " " + name;
    }
}
