package com.dpres.repository;

import com.dpres.entity.MockDrill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MockDrillRepository extends JpaRepository<MockDrill, Long> {
    List<MockDrill> findAllByOrderByScheduledAtDesc();
    long countByStatus(String status);
}
