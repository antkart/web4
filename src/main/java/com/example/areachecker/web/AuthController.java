package com.example.areachecker.web;

import com.example.areachecker.domain.AppUser;
import com.example.areachecker.repo.UserRepository;
import com.example.areachecker.web.dto.AuthRequest;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final SecurityContextRepository contextRepo;

    public AuthController(UserRepository users, PasswordEncoder encoder,
                          AuthenticationManager authManager, SecurityContextRepository contextRepo) {
        this.users = users;
        this.encoder = encoder;
        this.authManager = authManager;
        this.contextRepo = contextRepo;
    }

    @PostMapping("/register")
    public void register(@RequestBody @Valid AuthRequest req) {
        if (users.existsByUsername(req.username())) {
            throw new IllegalArgumentException("Пользователь уже существует");
        }
        String hash = encoder.encode(req.password());
        users.save(new AppUser(req.username(), hash));
    }

    @PostMapping("/login")
    public String login(@RequestBody @Valid AuthRequest req,
                        HttpServletRequest request,
                        HttpServletResponse response) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password())
        );

        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        SecurityContextHolder.setContext(ctx);

        contextRepo.saveContext(ctx, request, response);

        return req.username();
    }

    @PostMapping("/logout")
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        new SecurityContextLogoutHandler().logout(request, response, null);
    }

    @GetMapping("/me")
    public String me(Authentication authentication) {
        return authentication.getName();
    }
}
