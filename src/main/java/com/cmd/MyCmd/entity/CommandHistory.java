package com.cmd.MyCmd.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "command_history")
@Data
public class CommandHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String command;

    @Column(length = 3000)
    private String output;

    private long executionTimeMs;

    private LocalDateTime executedAt;

    protected CommandHistory() {}

    public CommandHistory(String command, String output, long executionTimeMs) {
        this.command = command;
        this.output = output;
        this.executionTimeMs = executionTimeMs;
        this.executedAt = LocalDateTime.now();
    }
}
