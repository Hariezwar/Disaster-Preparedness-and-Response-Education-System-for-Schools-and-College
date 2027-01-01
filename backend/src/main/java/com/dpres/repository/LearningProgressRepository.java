package com.dpres.repository;

import com.dpres.entity.LearningProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LearningProgressRepository extends JpaRepository<LearningProgress, Long> {
    List<LearningProgress> findByUserId(Long userId);
    Optional<LearningProgress> findByUserIdAndDisasterId(Long userId, Long disasterId);
    long countByUserIdAndCompletedTrue(Long userId);
}
