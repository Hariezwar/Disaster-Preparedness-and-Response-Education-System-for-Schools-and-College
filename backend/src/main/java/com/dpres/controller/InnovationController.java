package com.dpres.controller;

import com.dpres.entity.*;
import com.dpres.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class InnovationController {

    private final PreparednessChecklistRepository checklistRepo;
    private final LearningProgressRepository progressRepo;
    private final DisasterContentRepository disasterRepo;
    private final UserRepository userRepo;
    private final AchievementRepository achievementRepo;

    public InnovationController(PreparednessChecklistRepository checklistRepo,
                                LearningProgressRepository progressRepo,
                                DisasterContentRepository disasterRepo,
                                UserRepository userRepo,
                                AchievementRepository achievementRepo) {
        this.checklistRepo = checklistRepo;
        this.progressRepo = progressRepo;
        this.disasterRepo = disasterRepo;
        this.userRepo = userRepo;
        this.achievementRepo = achievementRepo;
    }

    // A. AI-Based Disaster Learning Assistant (Verified Knowledge Base)
    @PostMapping("/assistant/ask")
    public Map<String, String> askAssistant(@RequestBody Map<String, String> req) {
        String q = req.getOrDefault("question", "").toLowerCase();
        String answer;
        if (q.contains("earthquake") || q.contains("நிலநடுக்கம்")) {
            answer = "During an earthquake: DROP to your hands and knees, COVER your head and neck under a sturdy desk or table, and HOLD ON until the shaking stops. Stay away from glass windows and never use elevators.";
        } else if (q.contains("flood") || q.contains("வெள்ளம்")) {
            answer = "During a flood: Move immediately to higher ground. Never walk, swim, or drive through moving floodwater—just 6 inches of moving water can knock you down. Turn off main electricity if water enters the building.";
        } else if (q.contains("fire") || q.contains("தீ")) {
            answer = "During a fire: Raise the alarm immediately, evacuate using the nearest safe staircase (NEVER use elevators), stay low under smoke, and assemble at your designated muster point. If clothes catch fire: Stop, Drop, and Roll.";
        } else if (q.contains("tsunami") || q.contains("சுனாமி")) {
            answer = "Tsunami warning signs include a strong coastal earthquake, sudden unusual ocean recession (water pulling back), or a loud ocean roar. Move immediately to higher ground (30m+ elevation or 3km inland).";
        } else if (q.contains("cyclone") || q.contains("புயல்")) {
            answer = "During a cyclone: Follow official IMD/NDMA bulletins, stay indoors away from windows, and move to designated cyclone shelters if advised. Never go outside during the calm 'eye' of the storm.";
        } else if (q.contains("kit") || q.contains("prepare")) {
            answer = "An emergency kit should include: 3 days of drinking water & non-perishable food, flashlight with extra batteries, first-aid kit, whistle, essential medicines, copies of IDs, and a battery-powered radio.";
        } else if (q.contains("first aid") || q.contains("burn") || q.contains("bleeding")) {
            answer = "For minor burns, cool under running water for 10-20 minutes. For bleeding, apply firm direct pressure with a clean cloth. Note: First-aid content is educational—always call 108/112 for medical emergencies.";
        } else {
            answer = "I am your Disaster Preparedness Learning Assistant. Ask me about Earthquakes, Floods, Fires, Cyclones, Tsunamis, Emergency Kits, or First Aid! (Note: For real-time emergencies, always call 112 or follow official NDMA/IMD alerts.)";
        }
        return Map.of("answer", answer, "disclaimer", "Educational guidance based on NDMA/official protocols. Not a substitute for real-time emergency alerts.");
    }

    // E. Preparedness Checklist
    @GetMapping("/checklists")
    public List<PreparednessChecklist> getChecklist(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        List<PreparednessChecklist> list = checklistRepo.findByUserId(user.getId());
        if (list.isEmpty()) {
            List<String[]> defaults = List.of(
                    new String[]{"Emergency Kit", "3-day supply of drinking water & dry food"},
                    new String[]{"Emergency Kit", "Flashlight, extra batteries, and whistle"},
                    new String[]{"First Aid", "Sterile bandages, antiseptic wipes, and personal medicines"},
                    new String[]{"Contacts", "Saved 112, 101, 108, and Campus Safety numbers"},
                    new String[]{"Evacuation", "Identified two exits and the campus assembly point"}
            );
            for (String[] d : defaults) {
                PreparednessChecklist item = new PreparednessChecklist();
                item.setUser(user);
                item.setCategory(d[0]);
                item.setItemText(d[1]);
                checklistRepo.save(item);
            }
            list = checklistRepo.findByUserId(user.getId());
        }
        return list;
    }

    @PostMapping("/checklists")
    public PreparednessChecklist addChecklistItem(@RequestBody Map<String, String> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        PreparednessChecklist item = new PreparednessChecklist();
        item.setUser(user);
        item.setCategory(body.getOrDefault("category", "General"));
        item.setItemText(body.getOrDefault("itemText", ""));
        return checklistRepo.save(item);
    }

    @PutMapping("/checklists/{id}/toggle")
    public ResponseEntity<PreparednessChecklist> toggleChecklist(@PathVariable Long id) {
        PreparednessChecklist item = checklistRepo.findById(id).orElseThrow();
        item.setCompleted(!item.isCompleted());
        return ResponseEntity.ok(checklistRepo.save(item));
    }

    // Learning Progress
    @PostMapping("/progress/{disasterId}/complete")
    public ResponseEntity<?> markCompleted(@PathVariable Long disasterId, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        DisasterContent disaster = disasterRepo.findById(disasterId).orElseThrow();
        LearningProgress lp = progressRepo.findByUserIdAndDisasterId(user.getId(), disasterId)
                .orElse(new LearningProgress());
        boolean alreadyCompleted = lp.isCompleted();
        lp.setUser(user);
        lp.setDisaster(disaster);
        lp.setCompleted(true);
        lp.setLastAccessed(LocalDateTime.now());
        progressRepo.save(lp);

        if (!alreadyCompleted) {
            user.setPoints(user.getPoints() + 20);
            userRepo.save(user);
        }

        long completedCount = progressRepo.countByUserIdAndCompletedTrue(user.getId());
        if (completedCount == 1 && achievementRepo.findByUserIdOrderByEarnedAtDesc(user.getId()).stream()
                .noneMatch(a -> "First Responder Learner".equals(a.getBadgeName()))) {
            Achievement ach = new Achievement();
            ach.setUser(user);
            ach.setBadgeName("First Responder Learner");
            ach.setDescription("Completed your first disaster preparedness module");
            achievementRepo.save(ach);
        }
        return ResponseEntity.ok(Map.of("message", "Module marked as completed", "points", user.getPoints()));
    }
}
