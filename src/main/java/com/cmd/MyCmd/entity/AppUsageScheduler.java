package com.cmd.MyCmd.entity;

import com.cmd.MyCmd.service.AppUsageService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Component
public class AppUsageScheduler {

    private final AppUsageService appUsageService;

    public AppUsageScheduler(AppUsageService appUsageService) {
        this.appUsageService = appUsageService;
    }

    @Scheduled(fixedRate = 60000) // every 1 minute
    public void captureRunningApps() {

        try {
            Process process = Runtime.getRuntime().exec("tasklist");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            String line;
            while ((line = reader.readLine()) != null) {

                // Skip headers
                if (!line.endsWith(".exe")) continue;

                String appName = line.split("\\s+")[0];

                // Log 1 minute of usage
                appUsageService.logUsage(appName, 1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

