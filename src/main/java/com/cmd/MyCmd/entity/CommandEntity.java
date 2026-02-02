package com.cmd.MyCmd.entity;

import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.function.Function;

@RequiredArgsConstructor
@Getter
@Setter
@Data
public class CommandEntity {
    private final String commandName;       // Command name, e.g., "time"
    private final String description;       // What the command does
    private final Function<String[], String> executor; // Logic for the command

    public String execute(String[] args) {
        return executor.apply(args);
    }
}
