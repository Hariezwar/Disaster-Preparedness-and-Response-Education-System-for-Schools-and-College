package com.dpres.controller;

import com.dpres.entity.Institution;
import com.dpres.entity.Role;
import com.dpres.entity.User;
import com.dpres.repository.InstitutionRepository;
import com.dpres.repository.RoleRepository;
import com.dpres.repository.UserRepository;
import com.dpres.security.JwtUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final InstitutionRepository instRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authManager, UserRepository userRepo, RoleRepository roleRepo,
                          InstitutionRepository instRepo, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.authManager = authManager;
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.instRepo = instRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record RegisterRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6) String password,
            String phone,
            String role,
            String departmentOrGrade,
            String rollOrEmployeeId
    ) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        User user = userRepo.findByEmail(req.email()).orElseThrow();
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().getName());
        return ResponseEntity.ok(Map.of(
                "token", token,
                "user", Map.of(
                        "id", user.getId(),
                        "fullName", user.getFullName(),
                        "email", user.getEmail(),
                        "role", user.getRole().getName(),
                        "points", user.getPoints(),
                        "streakDays", user.getStreakDays(),
                        "preferredLanguage", user.getPreferredLanguage(),
                        "departmentOrGrade", user.getDepartmentOrGrade() != null ? user.getDepartmentOrGrade() : ""
                )
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepo.existsByEmail(req.email())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email is already registered"));
        }
        String roleName = (req.role() != null && req.role().equalsIgnoreCase("TEACHER")) ? "TEACHER" : "STUDENT";
        Role role = roleRepo.findByName(roleName).orElseThrow();
        Institution inst = instRepo.findAll().stream().findFirst().orElse(null);

        User user = new User();
        user.setFullName(req.fullName());
        user.setEmail(req.email());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setPhone(req.phone());
        user.setRole(role);
        user.setInstitution(inst);
        user.setDepartmentOrGrade(req.departmentOrGrade());
        user.setRollOrEmployeeId(req.rollOrEmployeeId());
        user = userRepo.save(user);

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().getName());
        return ResponseEntity.ok(Map.of(
                "message", "Registration successful",
                "token", token,
                "user", Map.of(
                        "id", user.getId(),
                        "fullName", user.getFullName(),
                        "email", user.getEmail(),
                        "role", user.getRole().getName()
                )
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        return ResponseEntity.ok(user);
    }
}
