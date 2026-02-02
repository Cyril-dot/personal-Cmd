package com.cmd.MyCmd.controller;

import com.cmd.MyCmd.entity.CommandResult;
import com.cmd.MyCmd.entity.ParsedCommand;
import com.cmd.MyCmd.service.CommandExecutionService;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commands")
public class CommandController {

    private final CommandExecutionService executionService;

    public CommandController(CommandExecutionService executionService) {
        this.executionService = executionService;
    }

    /**
     * Execute a command.
     * POST body: { "command": "print_out_files" }
     */
    @PostMapping("/execute")
    public ResponseEntity<CommandResult> executeCommand(@RequestBody CommandInput input) {

        // Parse raw input into command name + args
        ParsedCommand parsed = parseInput(input.getCommand());

        // Execute command
        CommandResult result = executionService.execute(parsed);

        // Return JSON output
        return ResponseEntity.ok(result);
    }

    private ParsedCommand parseInput(String rawInput) {
        if (rawInput == null || rawInput.isEmpty()) {
            throw new IllegalArgumentException("Command cannot be empty");
        }

        String[] parts = rawInput.trim().split("\\s+");
        String commandName = parts[0]; // first word is command
        String[] args = new String[parts.length - 1];
        if (parts.length > 1) {
            System.arraycopy(parts, 1, args, 0, parts.length - 1);
        }

        return new ParsedCommand(commandName.toLowerCase(), args);
    }

    @Data
    public static class CommandInput {
        private String command;
    }
}
