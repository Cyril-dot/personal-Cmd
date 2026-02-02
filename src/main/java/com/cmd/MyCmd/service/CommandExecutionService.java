package com.cmd.MyCmd.service;

import com.cmd.MyCmd.entity.CommandResult;
import com.cmd.MyCmd.entity.ParsedCommand;
import com.cmd.MyCmd.entity.CommandEntity;
import com.cmd.MyCmd.exceptions.CommandNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CommandExecutionService {

    private final CommandRegistryService registry;

    public CommandExecutionService(CommandRegistryService registry) {
        this.registry = registry;
    }

    /**
     * Executes a parsed command and returns the result.
     */
    public CommandResult execute(ParsedCommand parsedCommand) {

        long startTime = System.currentTimeMillis();

        // 1️⃣ Look up the command in the registry
        CommandEntity command = registry.getCommand(parsedCommand.getCommandName())
                .orElseThrow(() -> new CommandNotFoundException(parsedCommand.getCommandName()));

        String output;

        // 2️⃣ Execute the command safely
        try {
            output = command.execute(parsedCommand.getArgs());
        } catch (Exception e) {
            output = "Execution failed: " + e.getMessage();
        }

        long duration = System.currentTimeMillis() - startTime;

        // 3️⃣ Return result
        return new CommandResult(
                parsedCommand.getCommandName(),
                output,
                duration
        );
    }
}
