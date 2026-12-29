package com.palmergames.bukkit.towny.command.commandtrackers;

import com.palmergames.bukkit.towny.utils.GUIUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * This class provides a wrapper around a CommandExecutor object,
 * which allows the player source and thread of that executor to be tracked.
 */
public class CommandExecutorTracker implements TabExecutor {
	private final CommandExecutor executor;

	public CommandExecutorTracker(CommandExecutor executor) {
		this.executor = executor;
	}

	@Override
	public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
		GUIUtils.registerStartOfCommandExecution(sender);
		try {
			return executor.onCommand(sender, command, label, args);
		} finally {
			GUIUtils.registerEndOfCommandExecution(sender);
		}
	}

	@Override
	public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
		if (executor instanceof TabCompleter tabCompleter)
			return tabCompleter.onTabComplete(sender, command, alias, args);
		return null;
	}
}
