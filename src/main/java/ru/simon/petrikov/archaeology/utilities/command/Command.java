package ru.simon.petrikov.archaeology.utilities.command;

import org.bukkit.command.CommandExecutor;

public interface Command {
   String name();

   CommandExecutor commandExecutor();
}
