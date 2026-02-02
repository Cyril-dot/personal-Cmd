package com.cmd.MyCmd.controller;

import com.cmd.MyCmd.service.CommandRegistryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class CurrentDirectoryController {

    private final CommandRegistryService registryService;

    public CurrentDirectoryController(CommandRegistryService registryService) {
        this.registryService = registryService;
    }

    /**
     * Endpoint to get the current working directory
     * GET /api/current-directory
     */
    @GetMapping("/api/current-directory")
    public Map<String, String> getCurrentDirectory() {
        // Return JSON: { "currentDirectory": "..." }
        return Map.of("currentDirectory", registryService.getCurrentDirectory());
    }
}
