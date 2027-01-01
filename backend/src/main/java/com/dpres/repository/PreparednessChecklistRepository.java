package com.dpres.repository;

import com.dpres.entity.PreparednessChecklist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PreparednessChecklistRepository extends JpaRepository<PreparednessChecklist, Long> {
    List<PreparednessChecklist> findByUserId(Long userId);
}
