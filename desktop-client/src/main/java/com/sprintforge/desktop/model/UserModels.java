package com.sprintforge.desktop.model;

public final class UserModels {

    private UserModels() {
    }

    public record UserResponse(Long id, String username, String email, String role) {
        @Override
        public String toString() {
            return username;
        }
    }
}
