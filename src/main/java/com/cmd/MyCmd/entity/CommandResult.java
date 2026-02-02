package com.cmd.MyCmd.entity;

import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Data
@Getter
@Setter
public class CommandResult {
    private final String command;
    private final String output;
    private final long executionTimeMs;
}
