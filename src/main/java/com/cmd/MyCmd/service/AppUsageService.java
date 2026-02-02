package com.cmd.MyCmd.service;

import com.cmd.MyCmd.entity.AppUsage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AppUsageService {

    // In-memory storage (use DB later)
    private final List<AppUsage> usageLog = new ArrayList<>();

    /**
     * Save usage record
     */
    public void logUsage(String appName, long minutes) {
        usageLog.add(
                new AppUsage(
                        appName,
                        minutes,
                        LocalDateTime.now()
                )
        );
    }

    /**
     * Get usage since a given time
     */
    public List<AppUsage> getUsageSince(LocalDateTime time) {
        return usageLog.stream()
                .filter(u -> u.getTimestamp().isAfter(time))
                .toList();
    }
}

