package com.benefitsync.api.model;

public record Employee(
        String id,
        String firstName,
        String lastName,
        String department
) {
    public String fullName() {
        return firstName + " " + lastName;
    }
}
