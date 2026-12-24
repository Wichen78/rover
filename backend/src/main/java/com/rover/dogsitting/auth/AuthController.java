package com.rover.dogsitting.auth;

import com.rover.dogsitting.config.JwtService;
import com.rover.dogsitting.user.Role;
import com.rover.dogsitting.user.User;
import com.rover.dogsitting.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest r) {
        if (users.findByEmail(r.email()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email déjà utilisé");
        User u = new User();
        u.setEmail(r.email());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setFirstName(r.firstName());
        u.setRole(r.role());
        users.save(u);
        return new AuthResponse(jwt.generate(u), u.getId());
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest r) {
        User u = users.findByEmail(r.email())
                .filter(x -> encoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return new AuthResponse(jwt.generate(u), u.getId());
    }

    public record RegisterRequest(@Email String email, @Size(min = 8) String password,
                                  String firstName, Role role) {
    }

    public record LoginRequest(String email, String password) {
    }

    public record AuthResponse(String token, Long userId) {
    }
}
