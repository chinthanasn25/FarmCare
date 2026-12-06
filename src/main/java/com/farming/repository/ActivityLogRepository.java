package com.farming.repository;

import com.farming.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findTop8ByUserEmailIgnoreCaseOrderByTimestampDesc(String userEmail);
}
