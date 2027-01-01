package com.dpres.controller;

import com.dpres.entity.EmergencyContact;
import com.dpres.repository.EmergencyContactRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EmergencyAndEvacuationController {

    private final EmergencyContactRepository contactRepo;

    public EmergencyAndEvacuationController(EmergencyContactRepository contactRepo) {
        this.contactRepo = contactRepo;
    }

    @GetMapping("/contacts")
    public List<EmergencyContact> getContacts() {
        return contactRepo.findAll();
    }

    @PostMapping("/contacts")
    @PreAuthorize("hasRole('ADMIN')")
    public EmergencyContact addContact(@RequestBody EmergencyContact contact) {
        return contactRepo.save(contact);
    }

    @PutMapping("/contacts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateContact(@PathVariable Long id, @RequestBody EmergencyContact updated) {
        EmergencyContact c = contactRepo.findById(id).orElseThrow(() -> new RuntimeException("Contact not found"));
        c.setName(updated.getName());
        c.setPhoneNumber(updated.getPhoneNumber());
        c.setCategory(updated.getCategory());
        c.setDescription(updated.getDescription());
        return ResponseEntity.ok(contactRepo.save(c));
    }

    @DeleteMapping("/contacts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteContact(@PathVariable Long id) {
        contactRepo.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
