package com.cmd.MyCmd.exceptions;

public class CommandNotFoundException extends CommandException{
    public CommandNotFoundException(String command) {
        super("Unknown command: " + command);
    }
}
