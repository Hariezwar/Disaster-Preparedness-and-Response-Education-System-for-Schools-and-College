package com.dpres.controller;

import com.dpres.entity.Institution;
import com.dpres.repository.InstitutionRepository;
import com.dpres.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/institutions")
@PreAuthorize("hasRole('ADMIN')")
public class InstitutionController {

    private final InstitutionRepository instRepo;
    private final UserRepository userRepo;

    public InstitutionController(InstitutionRepository instRepo, UserRepository userRepo) {
        this.instRepo = instRepo;
        this.userRepo = userRepo;
    }

    @GetMapping
    public List<Institution> listInstitutions() {
        return instRepo.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createInstitution(@RequestBody Institution inst) {
        if (inst.getName() == null || inst.getName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Institution name is required"));
        }
        if (inst.getType() == null || inst.getType().isBlank()) {
            inst.setType("College");
        }
        return ResponseEntity.ok(instRepo.save(inst));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateInstitution(@PathVariable Long id, @RequestBody Institution updated) {
        Institution inst = instRepo.findById(id).orElseThrow(() -> new RuntimeException("Institution not found"));
        inst.setName(updated.getName());
        inst.setType(updated.getType());
        inst.setAddress(updated.getAddress());
        inst.setCity(updated.getCity());
        inst.setState(updated.getState());
        return ResponseEntity.ok(instRepo.save(inst));
    }

    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        Institution inst = instRepo.findById(id).orElseThrow(() -> new RuntimeException("Institution not found"));
        inst.setActive(!inst.isActive());
        instRepo.save(inst);
        return ResponseEntity.ok(Map.of("id", inst.getId(), "active", inst.isActive()));
    }
}
