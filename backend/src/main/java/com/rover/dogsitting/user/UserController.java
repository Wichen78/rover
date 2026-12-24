package com.rover.dogsitting.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository users;

    public record UpdateProfile(String firstName, String bio, String photoUrl) {
    }

    @GetMapping("/me")
    public UserDto me(Authentication auth) {
        User u = users.findById((Long) auth.getPrincipal()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return UserDto.from(u);
    }

    @PutMapping("/me")
    public UserDto update(@RequestBody UpdateProfile r, Authentication auth) {
        User u = users.findById((Long) auth.getPrincipal()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        u.setFirstName(r.firstName());
        u.setBio(r.bio());
        u.setPhotoUrl(r.photoUrl());
        return UserDto.from(users.save(u));
    }

    @GetMapping("/sitters")
    public List<UserDto> sitters() {
        return users.findByRole(Role.SITTER).stream().map(UserDto::from).toList();
    }

    @GetMapping("/{id}")
    public UserDto get(@PathVariable Long id) {
        return UserDto.from(users.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }
}
