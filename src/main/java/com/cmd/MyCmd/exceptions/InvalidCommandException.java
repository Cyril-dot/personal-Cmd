package com.cmd.MyCmd.exceptions;


public class InvalidCommandException extends CommandException {
    public InvalidCommandException(String message) {
        super(message);
    }
}