package com.cmd.MyCmd.service;// Import necessary classes
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Define the class for application opening logic
public class ApplicationOpener {
    private static final String[] COMMON_DIRECTORIES = {
            "C:\\Program Files",
            "C:\\Program Files (x86)",
            System.getProperty("user.home") + "\\AppData\\Local",
            System.getProperty("user.home") + "\\AppData\\Roaming"
    };

    public static String openApplication(String appName) {
        List<String> possibleNames = new ArrayList<>();
        possibleNames.add(appName + ".exe");

        for (String dir : COMMON_DIRECTORIES) {
            for (String name : possibleNames) {
                File file = new File(dir, name);
                if (file.exists()) {
                    try {
                        Runtime.getRuntime().exec(file.getAbsolutePath());
                        return "Opening " + appName + " from " + file.getAbsolutePath();
                    } catch (IOException e) {
                        return "Failed to open " + appName + ": " + e.getMessage();
                    }
                }
            }
        }

        // If not found, try direct execution (as a fallback)
        try {
            Runtime.getRuntime().exec(appName);
            return "Opening " + appName + " (direct execution)";
        } catch (IOException e) {
            return "Failed to open " + appName + ": " + e.getMessage();
        }
    }
}
