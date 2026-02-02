package com.cmd.MyCmd.service;

import com.cmd.MyCmd.entity.ParsedCommand;
import com.cmd.MyCmd.exceptions.InvalidCommandException;
import org.springframework.stereotype.Service;

@Service
public class CommandParsingService {

    public ParsedCommand parse(String input) {

        String[] parts = input.split("\\s+", 2);

        if (parts.length == 0) {
            throw new InvalidCommandException("Invalid command format");
        }

        String commandName = parts[0].toLowerCase();
        String[] args = new String[0];

        if (parts.length > 1) {
            args = parts[1].split("\\s+");
        }

        return new ParsedCommand(commandName, args);
    }
}
