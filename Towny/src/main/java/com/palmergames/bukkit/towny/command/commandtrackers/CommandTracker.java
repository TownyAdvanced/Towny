package com.palmergames.bukkit.towny.command.commandtrackers;

import com.palmergames.bukkit.towny.utils.GUIUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

/**
 * This class provides a wrapper around a Command object,
 * which allows the player source and thread of that command to be tracked.
 */
public class CommandTracker extends Command implements PluginIdentifiableCommand {
	private final Plugin plugin;
	private final Command command;

	public CommandTracker(Plugin plugin, Command command) {
		super(command.getName(), command.getDescription(), command.getUsage(), command.getAliases());
		this.plugin = plugin;
		this.command = command;
	}

	@Override
	public boolean execute(@NotNull CommandSender sender, @NotNull String alias, @NotNull String[] args) {
		GUIUtils.registerStartOfCommandExecution(sender);
		try {
			return command.execute(sender, alias, args);
		} finally {
			GUIUtils.registerEndOfCommandExecution(sender);
		}
	}

	@NotNull
	@Override
	public Plugin getPlugin() {
		return plugin;
	}
}
