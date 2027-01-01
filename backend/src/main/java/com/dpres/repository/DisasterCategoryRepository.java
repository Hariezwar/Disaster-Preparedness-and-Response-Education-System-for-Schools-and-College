package com.dpres.repository;

import com.dpres.entity.DisasterCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DisasterCategoryRepository extends JpaRepository<DisasterCategory, Long> {
    Optional<DisasterCategory> findByName(String name);
}
