package com.portfolio.jwtauth.service;
import com.portfolio.jwtauth.dto.*;
import com.portfolio.jwtauth.exception.InvalidCredentialsException;
import com.portfolio.jwtauth.exception.UsernameTakenException;
import com.portfolio.jwtauth.model.User;
import com.portfolio.jwtauth.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest req) {
        if (repo.existsByUsername(req.getUsername())) throw new UsernameTakenException("Username taken");
        if (repo.existsByEmail(req.getEmail())) throw new UsernameTakenException("Email already used");
        User u = new User();
        u.setUsername(req.getUsername()); u.setEmail(req.getEmail());
        u.setPassword(encoder.encode(req.getPassword()));
        repo.save(u);
        String token = jwtUtil.generateToken(u.getUsername(), u.getRole().name());
        return new AuthResponse(token, u.getUsername(), u.getRole().name());
    }

    public AuthResponse login(AuthRequest req) {
        User u = repo.findByUsername(req.getUsername())
            .orElseThrow(InvalidCredentialsException::new);
        if (!encoder.matches(req.getPassword(), u.getPassword())) throw new InvalidCredentialsException();
        String token = jwtUtil.generateToken(u.getUsername(), u.getRole().name());
        return new AuthResponse(token, u.getUsername(), u.getRole().name());
    }
}
