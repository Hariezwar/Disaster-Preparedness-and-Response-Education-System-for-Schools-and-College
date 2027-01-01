package com.dpres.controller;

import com.dpres.entity.QuizAttempt;
import com.dpres.entity.Role;
import com.dpres.entity.User;
import com.dpres.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final InstitutionRepository instRepo;
    private final PasswordEncoder passwordEncoder;
    private final LearningProgressRepository progressRepo;
    private final DisasterContentRepository disasterRepo;
    private final QuizAttemptRepository attemptRepo;

    public UserController(UserRepository userRepo, RoleRepository roleRepo, InstitutionRepository instRepo,
                          PasswordEncoder passwordEncoder, LearningProgressRepository progressRepo,
                          DisasterContentRepository disasterRepo, QuizAttemptRepository attemptRepo) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.instRepo = instRepo;
        this.passwordEncoder = passwordEncoder;
        this.progressRepo = progressRepo;
        this.disasterRepo = disasterRepo;
        this.attemptRepo = attemptRepo;
    }

    @GetMapping("/students-progress")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public List<Map<String, Object>> getStudentsProgress(Authentication auth) {
        User requester = userRepo.findByEmail(auth.getName()).orElseThrow();
        Long instId = requester.getInstitution() != null ? requester.getInstitution().getId() : null;
        long totalDisasters = disasterRepo.count();
        return userRepo.findByRoleName("STUDENT").stream()
                .filter(s -> instId == null || s.getInstitution() == null || s.getInstitution().getId().equals(instId))
                .map(s -> {
            long completedDisasters = progressRepo.countByUserIdAndCompletedTrue(s.getId());
            List<QuizAttempt> attempts = attemptRepo.findByUserIdOrderByCompletedAtDesc(s.getId());
            double avgQuiz = attempts.stream().mapToDouble(QuizAttempt::getPercentage).average().orElse(0.0);
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("fullName", s.getFullName());
            m.put("email", s.getEmail());
            m.put("departmentOrGrade", s.getDepartmentOrGrade() != null ? s.getDepartmentOrGrade() : "-");
            m.put("rollOrEmployeeId", s.getRollOrEmployeeId() != null ? s.getRollOrEmployeeId() : "-");
            m.put("points", s.getPoints());
            m.put("streakDays", s.getStreakDays());
            m.put("completedDisasters", completedDisasters);
            m.put("totalDisasters", totalDisasters);
            m.put("quizAttemptsCount", attempts.size());
            m.put("averageQuizScore", Math.round(avgQuiz * 10.0) / 10.0);
            return m;
        }).collect(Collectors.toList());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public List<User> listUsers() {
        return userRepo.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.isBlank() || userRepo.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Valid unique email is required"));
        }
        String roleName = body.getOrDefault("role", "STUDENT").toUpperCase();
        Role role = roleRepo.findByName(roleName).orElseThrow(() -> new RuntimeException("Invalid role"));
        User u = new User();
        u.setFullName(body.getOrDefault("fullName", "New User"));
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(body.getOrDefault("password", "Welcome@123")));
        u.setRole(role);
        u.setDepartmentOrGrade(body.get("departmentOrGrade"));
        u.setInstitution(instRepo.findAll().stream().findFirst().orElse(null));
        return ResponseEntity.ok(userRepo.save(u));
    }

    @PutMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id, Authentication auth) {
        User u = userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        if (u.getEmail().equalsIgnoreCase(auth.getName())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cannot deactivate your own administrator account"));
        }
        u.setActive(!u.isActive());
        userRepo.save(u);
        return ResponseEntity.ok(Map.of("id", u.getId(), "active", u.isActive()));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(Authentication auth, @RequestBody Map<String, String> body) {
        User u = userRepo.findByEmail(auth.getName()).orElseThrow();
        if (body.containsKey("fullName")) u.setFullName(body.get("fullName"));
        if (body.containsKey("phone")) u.setPhone(body.get("phone"));
        if (body.containsKey("departmentOrGrade")) u.setDepartmentOrGrade(body.get("departmentOrGrade"));
        if (body.containsKey("preferredLanguage")) u.setPreferredLanguage(body.get("preferredLanguage"));
        userRepo.save(u);
        return ResponseEntity.ok(u);
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(Authentication auth, @RequestBody Map<String, String> body) {
        User u = userRepo.findByEmail(auth.getName()).orElseThrow();
        String oldPass = body.get("oldPassword");
        String newPass = body.get("newPassword");
        if (oldPass == null || !passwordEncoder.matches(oldPass, u.getPasswordHash())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Current password is incorrect"));
        }
        if (newPass == null || newPass.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "New password must be at least 6 characters"));
        }
        u.setPasswordHash(passwordEncoder.encode(newPass));
        userRepo.save(u);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }
}
