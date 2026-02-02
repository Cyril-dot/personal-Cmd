package com.cmd.MyCmd.entity;

import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Data
@RequiredArgsConstructor
public class ParsedCommand {
    private final String commandName;
    private final String[] args; // Access with getArgs()
}

