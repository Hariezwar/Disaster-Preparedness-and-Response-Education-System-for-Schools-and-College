package com.dpres.repository;

import com.dpres.entity.DrillRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DrillRecordRepository extends JpaRepository<DrillRecord, Long> {
    List<DrillRecord> findByDrillId(Long drillId);
}
