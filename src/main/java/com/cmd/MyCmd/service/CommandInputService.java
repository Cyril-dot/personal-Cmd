package com.cmd.MyCmd.service;

import com.cmd.MyCmd.exceptions.InvalidCommandException;
import org.springframework.stereotype.Service;

@Service
public class CommandInputService {

    public String processInput(String rawInput) {

        if (rawInput == null) {
            throw new InvalidCommandException("Command input is missing");
        }

        String cleaned = rawInput.trim();

        if (cleaned.isEmpty()) {
            throw new InvalidCommandException("Command cannot be empty");
        }

        return cleaned;
    }
}

