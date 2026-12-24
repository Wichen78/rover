package com.rover.dogsitting.user;

public record UserDto(Long id, String firstName, String bio, String photoUrl, Role role) {

    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getFirstName(), u.getBio(), u.getPhotoUrl(), u.getRole());
    }
}
