package com.palmergames.bukkit.towny.utils;

import com.palmergames.bukkit.towny.object.Resident;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contains utility method for integrating Towny with a full GUI system
 *
 * The integration works as follows:
 * 1. In a "GUI For Towny" plugin, a player opens the GUI, and gets registered on the map below
 * 2. In the GUI plugin, the player then clicks a button (e.g. "Claim chunk for town")
 * 3, The GUI plugin then calls that command exactly as a player would (e.g. "/t claim")
 * 4. Towny then picks up the command, and tracks the executing thread against the player on the map below.
 * 5. Towny then executes the command.
 * 6. If the comman-executing thread later sends a message (as it usually does),
 *    Towny knows that a GUI-User is expecting a response, and fires a TownyMessageEvent,
 * 7. The GUI then picks up the TownyMessageEvent, and displays it inside the GUI rather than in chat.
 */
public class GUIUtils {

	private static final Map<Player, List<Thread>> playersUsingGUIToThreadsExecutingCommandsMap = new HashMap<>();

	public static void registerPlayerUsingGUI(Player player) {
		synchronized (playersUsingGUIToThreadsExecutingCommandsMap) {
			playersUsingGUIToThreadsExecutingCommandsMap.putIfAbsent(player, new ArrayList<>());
		}
	}

	public static void unregisterPlayerUsingGUI(Player player) {
		synchronized (playersUsingGUIToThreadsExecutingCommandsMap) {
			playersUsingGUIToThreadsExecutingCommandsMap.remove(player);
		}
	}

	public static void registerStartOfCommandExecution(CommandSender sender) {
		if (!(sender instanceof Player player))
			return;
		synchronized (playersUsingGUIToThreadsExecutingCommandsMap) {
			List<Thread> threads = playersUsingGUIToThreadsExecutingCommandsMap.get(player);
			if (threads != null)
				threads.add(Thread.currentThread());
		}
	}

	public static void registerEndOfCommandExecution(CommandSender sender) {
		if (!(sender instanceof Player player))
			return;
		synchronized (playersUsingGUIToThreadsExecutingCommandsMap) {
			List<Thread> threads = playersUsingGUIToThreadsExecutingCommandsMap.get(player);
			if (threads != null)
				threads.remove(Thread.currentThread());
		}
	}

	public static Player getGUIUserWithCommandBeingExecutedByThisThread(Object messageRecipient) {
		Player player;
		if (messageRecipient instanceof Player p)
			player = p;
		else if (messageRecipient instanceof Resident resident)
			player = resident.getPlayer();
		else
			return null;

		synchronized (playersUsingGUIToThreadsExecutingCommandsMap) {
			List<Thread> threadsExecutingCommands = playersUsingGUIToThreadsExecutingCommandsMap.get(player);
			if (threadsExecutingCommands != null && threadsExecutingCommands.contains(Thread.currentThread()))
				return player;
			else
				return null;
		}
	}
}
