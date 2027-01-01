package com.dpres.controller;

import com.dpres.entity.DisasterCategory;
import com.dpres.entity.DisasterContent;
import com.dpres.entity.FirstAidResource;
import com.dpres.repository.DisasterCategoryRepository;
import com.dpres.repository.DisasterContentRepository;
import com.dpres.repository.FirstAidResourceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DisasterController {

    private final DisasterContentRepository disasterRepo;
    private final DisasterCategoryRepository categoryRepo;
    private final FirstAidResourceRepository firstAidRepo;

    public DisasterController(DisasterContentRepository disasterRepo,
                              DisasterCategoryRepository categoryRepo,
                              FirstAidResourceRepository firstAidRepo) {
        this.disasterRepo = disasterRepo;
        this.categoryRepo = categoryRepo;
        this.firstAidRepo = firstAidRepo;
    }

    @GetMapping("/disasters")
    public List<DisasterContent> getDisasters(@RequestParam(required = false) String q,
                                            @RequestParam(required = false) Long categoryId) {
        if (q != null && !q.isBlank()) {
            return disasterRepo.findByTitleContainingIgnoreCaseOrSummaryContainingIgnoreCase(q, q);
        }
        if (categoryId != null) {
            return disasterRepo.findByCategoryId(categoryId);
        }
        return disasterRepo.findAll();
    }

    @GetMapping("/disasters/categories")
    public List<DisasterCategory> getCategories() {
        return categoryRepo.findAll();
    }

    @GetMapping("/disasters/{id}")
    public ResponseEntity<DisasterContent> getDisaster(@PathVariable Long id) {
        return disasterRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/disasters")
    @PreAuthorize("hasRole('ADMIN')")
    public DisasterContent createDisaster(@RequestBody DisasterContent content) {
        return disasterRepo.save(content);
    }

    @PutMapping("/disasters/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DisasterContent> updateDisaster(@PathVariable Long id, @RequestBody DisasterContent updated) {
        DisasterContent d = disasterRepo.findById(id).orElseThrow(() -> new RuntimeException("Disaster not found"));
        if (updated.getTitle() != null) d.setTitle(updated.getTitle());
        if (updated.getTitleTa() != null) d.setTitleTa(updated.getTitleTa());
        if (updated.getSummary() != null) d.setSummary(updated.getSummary());
        if (updated.getSummaryTa() != null) d.setSummaryTa(updated.getSummaryTa());
        if (updated.getBeforePrecautions() != null) d.setBeforePrecautions(updated.getBeforePrecautions());
        if (updated.getDuringInstructions() != null) d.setDuringInstructions(updated.getDuringInstructions());
        if (updated.getAfterPrecautions() != null) d.setAfterPrecautions(updated.getAfterPrecautions());
        if (updated.getSafetyTips() != null) d.setSafetyTips(updated.getSafetyTips());
        return ResponseEntity.ok(disasterRepo.save(d));
    }

    @DeleteMapping("/disasters/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteDisaster(@PathVariable Long id) {
        disasterRepo.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/first-aid")
    public List<FirstAidResource> getFirstAid() {
        return firstAidRepo.findAll();
    }
}
