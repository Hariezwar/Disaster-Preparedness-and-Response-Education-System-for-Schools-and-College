package com.dpres.repository;

import com.dpres.entity.DisasterContent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DisasterContentRepository extends JpaRepository<DisasterContent, Long> {
    Optional<DisasterContent> findBySlug(String slug);
    List<DisasterContent> findByCategoryId(Long categoryId);
    List<DisasterContent> findByTitleContainingIgnoreCaseOrSummaryContainingIgnoreCase(String title, String summary);
}
