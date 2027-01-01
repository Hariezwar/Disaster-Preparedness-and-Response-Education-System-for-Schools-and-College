package com.dpres.controller;

import com.dpres.entity.*;
import com.dpres.repository.*;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class AnalyticsAndReportController {

    private final UserRepository userRepo;
    private final QuizRepository quizRepo;
    private final QuizAttemptRepository attemptRepo;
    private final MockDrillRepository drillRepo;
    private final DisasterContentRepository disasterRepo;
    private final LearningProgressRepository progressRepo;
    private final PreparednessChecklistRepository checklistRepo;
    private final AchievementRepository achievementRepo;

    public AnalyticsAndReportController(UserRepository userRepo, QuizRepository quizRepo,
                                        QuizAttemptRepository attemptRepo, MockDrillRepository drillRepo,
                                        DisasterContentRepository disasterRepo,
                                        LearningProgressRepository progressRepo,
                                        PreparednessChecklistRepository checklistRepo,
                                        AchievementRepository achievementRepo) {
        this.userRepo = userRepo;
        this.quizRepo = quizRepo;
        this.attemptRepo = attemptRepo;
        this.drillRepo = drillRepo;
        this.disasterRepo = disasterRepo;
        this.progressRepo = progressRepo;
        this.checklistRepo = checklistRepo;
        this.achievementRepo = achievementRepo;
    }

    @GetMapping("/analytics/student-summary")
    public Map<String, Object> getStudentSummary(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        List<DisasterContent> allDisasters = disasterRepo.findAll();
        List<LearningProgress> progressList = progressRepo.findByUserId(user.getId());
        Set<Long> completedIds = progressList.stream()
                .filter(LearningProgress::isCompleted)
                .map(lp -> lp.getDisaster().getId())
                .collect(Collectors.toSet());

        List<DisasterContent> recommended = allDisasters.stream()
                .filter(d -> !completedIds.contains(d.getId()))
                .limit(3)
                .collect(Collectors.toList());

        List<PreparednessChecklist> checklist = checklistRepo.findByUserId(user.getId());
        long checklistDone = checklist.stream().filter(PreparednessChecklist::isCompleted).count();

        List<QuizAttempt> attempts = attemptRepo.findByUserIdOrderByCompletedAtDesc(user.getId());
        double avgQuiz = attempts.stream().mapToDouble(QuizAttempt::getPercentage).average().orElse(0.0);
        double bestQuiz = attempts.stream().mapToDouble(QuizAttempt::getPercentage).max().orElse(0.0);

        List<MockDrill> upcomingDrills = drillRepo.findAllByOrderByScheduledAtDesc().stream()
                .filter(d -> "SCHEDULED".equalsIgnoreCase(d.getStatus()))
                .limit(4)
                .collect(Collectors.toList());

        List<Achievement> achievements = achievementRepo.findByUserIdOrderByEarnedAtDesc(user.getId());

        int totalItems = allDisasters.size() + Math.max(checklist.size(), 5);
        int doneItems = completedIds.size() + (int) checklistDone;
        int prepPct = totalItems > 0 ? Math.min(100, (int) Math.round((doneItems * 100.0) / totalItems)) : 0;

        Map<String, Object> result = new HashMap<>();
        result.put("points", user.getPoints());
        result.put("streakDays", user.getStreakDays());
        result.put("completedDisasters", completedIds.size());
        result.put("totalDisasters", allDisasters.size());
        result.put("checklistCompleted", checklistDone);
        result.put("checklistTotal", checklist.size());
        result.put("preparednessPercentage", prepPct);
        result.put("quizAttemptsCount", attempts.size());
        result.put("averageQuizScore", Math.round(avgQuiz * 10.0) / 10.0);
        result.put("bestQuizScore", Math.round(bestQuiz * 10.0) / 10.0);
        result.put("recentAttempts", attempts.stream().limit(5).map(a -> Map.<String, Object>of(
                "id", a.getId(),
                "score", a.getScore(),
                "totalMarks", a.getTotalMarks(),
                "percentage", a.getPercentage(),
                "passed", a.isPassed(),
                "completedAt", a.getCompletedAt().toString(),
                "quiz", Map.of("id", a.getQuiz().getId(), "title", a.getQuiz().getTitle())
        )).collect(Collectors.toList()));
        result.put("recommendedModules", recommended.stream().map(d -> Map.<String, Object>of(
                "id", d.getId(),
                "title", d.getTitle(),
                "category", Map.of("name", d.getCategory().getName())
        )).collect(Collectors.toList()));
        result.put("upcomingDrills", upcomingDrills.stream().map(d -> Map.<String, Object>of(
                "id", d.getId(),
                "title", d.getTitle(),
                "status", d.getStatus(),
                "scheduledAt", d.getScheduledAt().toString(),
                "targetGroup", d.getTargetGroup()
        )).collect(Collectors.toList()));
        result.put("achievements", achievements.stream().map(a -> Map.<String, Object>of(
                "id", a.getId(),
                "badgeName", a.getBadgeName(),
                "description", a.getDescription() != null ? a.getDescription() : ""
        )).collect(Collectors.toList()));
        result.put("recentActivities", progressList.stream().limit(5).map(lp -> Map.<String, Object>of(
                "id", lp.getId(),
                "title", lp.getDisaster().getTitle(),
                "completed", lp.isCompleted(),
                "lastAccessed", lp.getLastAccessed().toString()
        )).collect(Collectors.toList()));
        return result;
    }

    @GetMapping("/analytics/teacher-summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Map<String, Object> getTeacherSummary() {
        List<QuizAttempt> attempts = attemptRepo.findAll();
        double avgScore = attempts.stream().mapToDouble(QuizAttempt::getPercentage).average().orElse(0.0);
        List<Map<String, Object>> recentAttempts = attempts.stream()
                .sorted(Comparator.comparing(QuizAttempt::getCompletedAt).reversed())
                .limit(6)
                .map(a -> Map.<String, Object>of(
                        "studentName", a.getUser().getFullName(),
                        "quizTitle", a.getQuiz().getTitle(),
                        "score", a.getScore() + "/" + a.getTotalMarks(),
                        "percentage", a.getPercentage(),
                        "passed", a.isPassed(),
                        "completedAt", a.getCompletedAt().toString()
                )).collect(Collectors.toList());

        return Map.of(
                "totalStudents", userRepo.countByRoleName("STUDENT"),
                "totalQuizzes", quizRepo.count(),
                "averageStudentScore", Math.round(avgScore * 10.0) / 10.0,
                "upcomingDrills", drillRepo.countByStatus("SCHEDULED"),
                "completedDrills", drillRepo.countByStatus("COMPLETED"),
                "totalAttempts", attempts.size(),
                "recentAttempts", recentAttempts
        );
    }

    @GetMapping("/analytics/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Map<String, Object> getSummary() {
        List<QuizAttempt> attempts = attemptRepo.findAll();
        double avgScore = attempts.stream().mapToDouble(QuizAttempt::getPercentage).average().orElse(0.0);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalStudents", userRepo.countByRoleName("STUDENT"));
        summary.put("totalTeachers", userRepo.countByRoleName("TEACHER"));
        summary.put("totalQuizzes", quizRepo.count());
        summary.put("totalAttempts", attempts.size());
        summary.put("averageQuizScore", Math.round(avgScore * 10.0) / 10.0);
        summary.put("upcomingDrills", drillRepo.countByStatus("SCHEDULED"));
        summary.put("completedDrills", drillRepo.countByStatus("COMPLETED"));
        summary.put("totalDrills", drillRepo.count());
        summary.put("totalDisasters", disasterRepo.count());
        return summary;
    }

    @GetMapping("/reports/export/csv")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<byte[]> exportCsv() {
        List<QuizAttempt> attempts = attemptRepo.findAll();
        StringBuilder sb = new StringBuilder("Attempt ID,Student Name,Email,Quiz Title,Score,Total Marks,Percentage,Completed At\n");
        for (QuizAttempt a : attempts) {
            sb.append(a.getId()).append(",")
              .append("\"").append(a.getUser().getFullName()).append("\",")
              .append(a.getUser().getEmail()).append(",")
              .append("\"").append(a.getQuiz().getTitle()).append("\",")
              .append(a.getScore()).append(",")
              .append(a.getTotalMarks()).append(",")
              .append(a.getPercentage()).append("%,")
              .append(a.getCompletedAt()).append("\n");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=preparedness_report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/reports/export/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<byte[]> exportPdf() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4);
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        doc.add(new Paragraph("Disaster Preparedness & Response Education System", titleFont));
        doc.add(new Paragraph("Assessment & Preparedness Summary Report\n\n"));

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.addCell("Student");
        table.addCell("Quiz");
        table.addCell("Score");
        table.addCell("Percentage");
        table.addCell("Date");

        for (QuizAttempt a : attemptRepo.findAll()) {
            table.addCell(a.getUser().getFullName());
            table.addCell(a.getQuiz().getTitle());
            table.addCell(a.getScore() + "/" + a.getTotalMarks());
            table.addCell(a.getPercentage() + "%");
            table.addCell(a.getCompletedAt().toLocalDate().toString());
        }
        doc.add(table);
        doc.close();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=preparedness_report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(out.toByteArray());
    }
}
