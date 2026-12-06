package com.farming.service;

import com.farming.entity.ActivityLog;

import java.util.List;

public interface ActivityService {
    void log(String userEmail, String description, String category, String targetRoute);
    List<ActivityLog> findRecentForUser(String userEmail);
}
