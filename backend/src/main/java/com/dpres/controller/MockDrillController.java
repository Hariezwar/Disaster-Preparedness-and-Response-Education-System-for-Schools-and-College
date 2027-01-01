package com.dpres.controller;

import com.dpres.entity.DrillRecord;
import com.dpres.entity.MockDrill;
import com.dpres.entity.User;
import com.dpres.repository.DrillRecordRepository;
import com.dpres.repository.MockDrillRepository;
import com.dpres.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/drills")
public class MockDrillController {

    private final MockDrillRepository drillRepo;
    private final DrillRecordRepository recordRepo;
    private final UserRepository userRepo;

    public MockDrillController(MockDrillRepository drillRepo, DrillRecordRepository recordRepo, UserRepository userRepo) {
        this.drillRepo = drillRepo;
        this.recordRepo = recordRepo;
        this.userRepo = userRepo;
    }

    @GetMapping
    public List<MockDrill> listDrills() {
        return drillRepo.findAllByOrderByScheduledAtDesc();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public MockDrill scheduleDrill(@RequestBody MockDrill drill, Authentication auth) {
        User creator = userRepo.findByEmail(auth.getName()).orElseThrow();
        drill.setCreatedBy(creator);
        return drillRepo.save(drill);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        MockDrill drill = drillRepo.findById(id).orElseThrow();
        drill.setStatus(body.getOrDefault("status", "COMPLETED"));
        return ResponseEntity.ok(drillRepo.save(drill));
    }

    @GetMapping("/{id}/records")
    public List<DrillRecord> getRecords(@PathVariable Long id) {
        return recordRepo.findByDrillId(id);
    }

    @PostMapping("/{id}/records")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public DrillRecord addRecord(@PathVariable Long id, @RequestBody DrillRecord record, Authentication auth) {
        MockDrill drill = drillRepo.findById(id).orElseThrow();
        User recorder = userRepo.findByEmail(auth.getName()).orElseThrow();
        record.setDrill(drill);
        record.setRecordedBy(recorder);
        drill.setStatus("COMPLETED");
        drillRepo.save(drill);
        return recordRepo.save(record);
    }
}
