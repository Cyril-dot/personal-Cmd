package com.cmd.MyCmd.service;

import com.cmd.MyCmd.entity.CommandHistory;
import com.cmd.MyCmd.entity.CommandResult;
import com.cmd.MyCmd.entity.repo.CommandHistoryRepository;
import org.springframework.stereotype.Service;

@Service
public class CommandHistoryService {

    private final CommandHistoryRepository repository;

    public CommandHistoryService(CommandHistoryRepository repository) {
        this.repository = repository;
    }

    public void save(CommandResult result) {
        CommandHistory history = new CommandHistory(
                result.getCommand(),
                result.getOutput(),
                result.getExecutionTimeMs()
        );
        repository.save(history);
    }
}
