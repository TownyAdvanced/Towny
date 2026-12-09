package com.palmergames.bukkit.towny.command.commandtrackers;

import com.palmergames.bukkit.towny.utils.GUIUtils;
import org.bukkit.command.CommandSender;

/**
 * This class provides a wrapper around a runnable object,
 * which allows the player source and thread of that runnable to be tracked.
 */
public class RunnableTracker implements Runnable {
	private final CommandSender sender;
	private final Runnable task;

	public RunnableTracker(CommandSender sender, Runnable task) {
		this.sender = sender;
		this.task = task;
	}

	@Override
	public void run() {
		GUIUtils.registerStartOfCommandExecution(sender);
		try {
			task.run();
		} finally {
			GUIUtils.registerEndOfCommandExecution(sender);
		}
	}
}
