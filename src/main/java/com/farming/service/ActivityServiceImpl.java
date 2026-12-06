package com.farming.service;

import com.farming.entity.ActivityLog;
import com.farming.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityServiceImpl implements ActivityService {

    private final ActivityLogRepository repository;

    public ActivityServiceImpl(ActivityLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public void log(String userEmail, String description, String category, String targetRoute) {
        if (userEmail == null || userEmail.isBlank()) {
            return;
        }
        ActivityLog entry = new ActivityLog();
        entry.setUserEmail(userEmail);
        entry.setDescription(description);
        entry.setCategory(category);
        entry.setTargetRoute(targetRoute);
        entry.setTimestamp(LocalDateTime.now());
        repository.save(entry);
    }

    @Override
    public List<ActivityLog> findRecentForUser(String userEmail) {
        if (userEmail == null || userEmail.isBlank()) {
            return List.of();
        }
        return repository.findTop8ByUserEmailIgnoreCaseOrderByTimestampDesc(userEmail);
    }
}
