package com.dpres.controller;

import com.dpres.entity.*;
import com.dpres.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizRepository quizRepo;
    private final QuizAttemptRepository attemptRepo;
    private final QuizAnswerRepository answerRepo;
    private final UserRepository userRepo;

    // Server-side timer tracking: key = "userId:quizId" -> startedAt
    private final Map<String, LocalDateTime> activeTimers = new ConcurrentHashMap<>();

    public QuizController(QuizRepository quizRepo, QuizAttemptRepository attemptRepo,
                          QuizAnswerRepository answerRepo, UserRepository userRepo) {
        this.quizRepo = quizRepo;
        this.attemptRepo = attemptRepo;
        this.answerRepo = answerRepo;
        this.userRepo = userRepo;
    }

    @GetMapping
    public List<Map<String, Object>> listQuizzes(@RequestParam(required = false) String category, Authentication auth) {
        User user = auth != null ? userRepo.findByEmail(auth.getName()).orElse(null) : null;
        Set<Long> completedQuizIds = user != null
                ? attemptRepo.findByUserIdOrderByCompletedAtDesc(user.getId()).stream()
                    .map(a -> a.getQuiz().getId()).collect(Collectors.toSet())
                : Set.of();

        return quizRepo.findByActiveTrue().stream()
                .filter(q -> category == null || category.isBlank() || category.equalsIgnoreCase("ALL")
                        || (q.getCategoryName() != null && q.getCategoryName().equalsIgnoreCase(category)))
                .map(q -> {
                    int totalMarks = q.getQuestions().stream().mapToInt(QuizQuestion::getMarks).sum();
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", q.getId());
                    m.put("title", q.getTitle());
                    m.put("titleTa", q.getTitleTa());
                    m.put("description", q.getDescription());
                    m.put("categoryName", q.getCategoryName() != null ? q.getCategoryName() : "General");
                    m.put("difficulty", q.getDifficulty());
                    m.put("timeLimitMinutes", q.getTimeLimitMinutes());
                    m.put("passingPercentage", q.getPassingPercentage());
                    m.put("assignedGroup", q.getAssignedGroup());
                    m.put("questionCount", q.getQuestions().size());
                    m.put("totalMarks", totalMarks);
                    m.put("attempted", completedQuizIds.contains(q.getId()));
                    return m;
                }).collect(Collectors.toList());
    }

    @GetMapping("/dashboard-stats")
    public Map<String, Object> getQuizDashboardStats(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        List<Quiz> allQuizzes = quizRepo.findByActiveTrue();
        List<QuizAttempt> attempts = attemptRepo.findByUserIdOrderByCompletedAtDesc(user.getId());

        Set<Long> completedIds = attempts.stream().map(a -> a.getQuiz().getId()).collect(Collectors.toSet());
        double avgScore = attempts.stream().mapToDouble(QuizAttempt::getPercentage).average().orElse(0.0);
        double highestScore = attempts.stream().mapToDouble(QuizAttempt::getPercentage).max().orElse(0.0);

        Map<String, Double> categoryPerf = attempts.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getQuiz().getCategoryName() != null ? a.getQuiz().getCategoryName() : "General",
                        Collectors.averagingDouble(QuizAttempt::getPercentage)
                ));

        List<Map<String, Object>> recentAttemptDtos = attempts.stream().limit(10).map(a -> Map.<String, Object>of(
                "id", a.getId(),
                "score", a.getScore(),
                "totalMarks", a.getTotalMarks(),
                "percentage", a.getPercentage(),
                "passed", a.isPassed(),
                "completedAt", a.getCompletedAt().toString(),
                "quiz", Map.of(
                        "id", a.getQuiz().getId(),
                        "title", a.getQuiz().getTitle(),
                        "categoryName", a.getQuiz().getCategoryName() != null ? a.getQuiz().getCategoryName() : "General"
                )
        )).collect(Collectors.toList());

        return Map.of(
                "availableQuizzes", allQuizzes.size(),
                "completedQuizzes", completedIds.size(),
                "pendingQuizzes", Math.max(0, allQuizzes.size() - completedIds.size()),
                "totalAttempts", attempts.size(),
                "averageScore", Math.round(avgScore * 10.0) / 10.0,
                "highestScore", Math.round(highestScore * 10.0) / 10.0,
                "categoryPerformance", categoryPerf,
                "recentAttempts", recentAttemptDtos
        );
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<?> startQuiz(@PathVariable Long id, Authentication auth) {
        Quiz quiz = quizRepo.findById(id).orElseThrow(() -> new RuntimeException("Quiz not found"));
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();

        String timerKey = user.getId() + ":" + quiz.getId();
        LocalDateTime startedAt = activeTimers.computeIfAbsent(timerKey, k -> LocalDateTime.now());
        long elapsedSeconds = Duration.between(startedAt, LocalDateTime.now()).getSeconds();
        long totalSeconds = quiz.getTimeLimitMinutes() * 60L;
        long remainingSeconds = Math.max(0, totalSeconds - elapsedSeconds);

        // Strip isCorrect from options before sending to student
        List<Map<String, Object>> safeQuestions = quiz.getQuestions().stream().map(q -> {
            Map<String, Object> qm = new LinkedHashMap<>();
            qm.put("id", q.getId());
            qm.put("questionText", q.getQuestionText());
            qm.put("marks", q.getMarks());
            qm.put("options", q.getOptions().stream().map(o -> Map.of(
                    "id", o.getId(),
                    "optionText", o.getOptionText()
            )).collect(Collectors.toList()));
            return qm;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "quizId", quiz.getId(),
                "title", quiz.getTitle(),
                "categoryName", quiz.getCategoryName() != null ? quiz.getCategoryName() : "General",
                "timeLimitMinutes", quiz.getTimeLimitMinutes(),
                "passingPercentage", quiz.getPassingPercentage(),
                "remainingSeconds", remainingSeconds,
                "questions", safeQuestions
        ));
    }

    @PostMapping("/{id}/submit")
    @Transactional
    public ResponseEntity<?> submitQuiz(@PathVariable Long id,
                                        @RequestBody Map<Long, Long> answers,
                                        Authentication auth) {
        Quiz quiz = quizRepo.findById(id).orElseThrow(() -> new RuntimeException("Quiz not found"));
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();

        String timerKey = user.getId() + ":" + quiz.getId();
        LocalDateTime startedAt = activeTimers.remove(timerKey);
        if (startedAt == null) startedAt = LocalDateTime.now().minusMinutes(1);
        int timeTakenSeconds = (int) Math.max(1, Duration.between(startedAt, LocalDateTime.now()).getSeconds());

        int score = 0, totalMarks = 0, correctCount = 0, incorrectCount = 0, unansweredCount = 0;
        List<Map<String, Object>> feedback = new ArrayList<>();
        List<QuizAnswer> savedAnswers = new ArrayList<>();

        QuizAttempt attempt = new QuizAttempt();
        attempt.setUser(user);
        attempt.setQuiz(quiz);
        attempt.setStartedAt(startedAt);
        attempt.setTimeTakenSeconds(timeTakenSeconds);

        for (QuizQuestion q : quiz.getQuestions()) {
            totalMarks += q.getMarks();
            Long selectedOptId = answers.get(q.getId());
            QuizOption correctOpt = q.getOptions().stream().filter(QuizOption::isCorrect).findFirst().orElse(null);
            boolean isCorrect = correctOpt != null && correctOpt.getId().equals(selectedOptId);

            if (selectedOptId == null) {
                unansweredCount++;
            } else if (isCorrect) {
                correctCount++;
                score += q.getMarks();
            } else {
                incorrectCount++;
            }

            QuizAnswer qa = new QuizAnswer();
            qa.setAttempt(attempt);
            qa.setQuestion(q);
            qa.setSelectedOptionId(selectedOptId);
            qa.setCorrect(isCorrect);
            savedAnswers.add(qa);

            String selectedText = q.getOptions().stream()
                    .filter(o -> o.getId().equals(selectedOptId))
                    .map(QuizOption::getOptionText).findFirst().orElse("Not Answered");

            feedback.add(Map.of(
                    "questionId", q.getId(),
                    "questionText", q.getQuestionText(),
                    "correct", isCorrect,
                    "selectedOptionText", selectedText,
                    "correctOptionText", correctOpt != null ? correctOpt.getOptionText() : "",
                    "explanation", q.getExplanation() != null ? q.getExplanation() : ""
            ));
        }

        double pct = totalMarks > 0 ? Math.round((score * 1000.0) / totalMarks) / 10.0 : 0.0;
        boolean passed = pct >= quiz.getPassingPercentage();

        attempt.setScore(score);
        attempt.setTotalMarks(totalMarks);
        attempt.setPercentage(pct);
        attempt.setPassed(passed);
        attempt.setCorrectCount(correctCount);
        attempt.setIncorrectCount(incorrectCount);
        attempt.setUnansweredCount(unansweredCount);
        attempt = attemptRepo.save(attempt);
        answerRepo.saveAll(savedAnswers);

        int pointsEarned = score * 10;
        user.setPoints(user.getPoints() + pointsEarned);
        userRepo.save(user);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("attemptId", attempt.getId());
        result.put("score", score);
        result.put("totalMarks", totalMarks);
        result.put("percentage", pct);
        result.put("passed", passed);
        result.put("passingPercentage", quiz.getPassingPercentage());
        result.put("correctCount", correctCount);
        result.put("incorrectCount", incorrectCount);
        result.put("unansweredCount", unansweredCount);
        result.put("timeTakenSeconds", timeTakenSeconds);
        result.put("pointsEarned", pointsEarned);
        result.put("feedback", feedback);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/attempts/{attemptId}/review")
    public ResponseEntity<?> reviewAttempt(@PathVariable Long attemptId, Authentication auth) {
        QuizAttempt attempt = attemptRepo.findById(attemptId).orElseThrow(() -> new RuntimeException("Attempt not found"));
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        if (!attempt.getUser().getId().equals(user.getId()) &&
                !user.getRole().getName().equals("ADMIN") && !user.getRole().getName().equals("TEACHER")) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }
        List<QuizAnswer> answers = answerRepo.findByAttemptId(attemptId);
        List<Map<String, Object>> review = answers.stream().map(a -> {
            QuizQuestion q = a.getQuestion();
            String selectedText = q.getOptions().stream()
                    .filter(o -> o.getId().equals(a.getSelectedOptionId()))
                    .map(QuizOption::getOptionText).findFirst().orElse("Not Answered");
            String correctText = q.getOptions().stream()
                    .filter(QuizOption::isCorrect)
                    .map(QuizOption::getOptionText).findFirst().orElse("");
            return Map.<String, Object>of(
                    "questionText", q.getQuestionText(),
                    "selectedOptionText", selectedText,
                    "correctOptionText", correctText,
                    "correct", a.isCorrect(),
                    "explanation", q.getExplanation() != null ? q.getExplanation() : ""
            );
        }).collect(Collectors.toList());

        Map<String, Object> attemptInfo = Map.of(
                "id", attempt.getId(),
                "score", attempt.getScore(),
                "totalMarks", attempt.getTotalMarks(),
                "percentage", attempt.getPercentage(),
                "passed", attempt.isPassed(),
                "quiz", Map.of("id", attempt.getQuiz().getId(), "title", attempt.getQuiz().getTitle())
        );
        return ResponseEntity.ok(Map.of("attempt", attemptInfo, "review", review));
    }

    @GetMapping("/my-attempts")
    public List<QuizAttempt> myAttempts(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        return attemptRepo.findByUserIdOrderByCompletedAtDesc(user.getId());
    }

    @GetMapping("/all-attempts")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public List<QuizAttempt> allAttempts() {
        return attemptRepo.findAll();
    }

    @GetMapping("/{id}/manage")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<?> getQuizForManage(@PathVariable Long id, Authentication auth) {
        Quiz quiz = quizRepo.findById(id).orElseThrow(() -> new RuntimeException("Quiz not found"));
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole().getName().equals("TEACHER") && quiz.getCreatedBy() != null
                && !quiz.getCreatedBy().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "You can only manage quizzes you created"));
        }
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("id", quiz.getId());
        dto.put("title", quiz.getTitle());
        dto.put("description", quiz.getDescription());
        dto.put("categoryName", quiz.getCategoryName());
        dto.put("difficulty", quiz.getDifficulty());
        dto.put("timeLimitMinutes", quiz.getTimeLimitMinutes());
        dto.put("passingPercentage", quiz.getPassingPercentage());
        dto.put("questions", quiz.getQuestions());
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Transactional
    public ResponseEntity<?> updateQuiz(@PathVariable Long id, @RequestBody Quiz updated, Authentication auth) {
        Quiz existing = quizRepo.findById(id).orElseThrow(() -> new RuntimeException("Quiz not found"));
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole().getName().equals("TEACHER") && existing.getCreatedBy() != null
                && !existing.getCreatedBy().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "You can only edit quizzes you created"));
        }
        if (updated.getTitle() == null || updated.getTitle().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Quiz title is required"));
        }
        if (updated.getTimeLimitMinutes() < 1 || updated.getPassingPercentage() < 1 || updated.getPassingPercentage() > 100) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid duration or passing percentage"));
        }

        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setCategoryName(updated.getCategoryName());
        existing.setDifficulty(updated.getDifficulty());
        existing.setTimeLimitMinutes(updated.getTimeLimitMinutes());
        existing.setPassingPercentage(updated.getPassingPercentage());

        boolean hasAttempts = !attemptRepo.findByQuizIdOrderByPercentageDesc(id).isEmpty();
        if (!hasAttempts && updated.getQuestions() != null && !updated.getQuestions().isEmpty()) {
            existing.getQuestions().clear();
            for (QuizQuestion q : updated.getQuestions()) {
                q.setQuiz(existing);
                if (q.getOptions() != null) {
                    for (QuizOption o : q.getOptions()) {
                        o.setQuestion(q);
                    }
                }
                existing.getQuestions().add(q);
            }
        }
        quizRepo.save(existing);
        String msg = hasAttempts
                ? "Quiz metadata updated. Questions preserved because students have already attempted this quiz."
                : "Quiz updated successfully.";
        return ResponseEntity.ok(Map.of("message", msg, "id", existing.getId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<?> createQuiz(@RequestBody Quiz quiz, Authentication auth) {
        if (quiz.getTitle() == null || quiz.getTitle().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Quiz title is required"));
        }
        if (quiz.getQuestions() == null || quiz.getQuestions().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "At least one question is required"));
        }
        User creator = userRepo.findByEmail(auth.getName()).orElseThrow();
        quiz.setCreatedBy(creator);
        for (QuizQuestion q : quiz.getQuestions()) {
            q.setQuiz(quiz);
            if (q.getOptions() != null) {
                for (QuizOption o : q.getOptions()) {
                    o.setQuestion(q);
                }
            }
        }
        return ResponseEntity.ok(quizRepo.save(quiz));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<?> deleteQuiz(@PathVariable Long id, Authentication auth) {
        Quiz quiz = quizRepo.findById(id).orElseThrow(() -> new RuntimeException("Quiz not found"));
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole().getName().equals("TEACHER") && quiz.getCreatedBy() != null
                && !quiz.getCreatedBy().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "You can only delete quizzes you created"));
        }
        quizRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Quiz deleted"));
    }
}
