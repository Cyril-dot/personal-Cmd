package com.cmd.MyCmd.entity.repo;


import com.cmd.MyCmd.entity.CommandHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandHistoryRepository
        extends JpaRepository<CommandHistory, Long> {
}

