package com.palmergames.bukkit.towny.event;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class TownyMessageEvent extends Event implements Cancellable {
	private static final HandlerList HANDLER_LIST = new HandlerList();
	private final Player recipient;
	private final Component message;
	private boolean cancelled;

	public TownyMessageEvent(Player recipient, Component message) {
		super(!Bukkit.getServer().isPrimaryThread());
		this.recipient = recipient;
		this.message = message;
	}

	public Player getRecipient() {
		return recipient;
	}

	public Component getMessage() {
		return message;
	}

	@Override
	public boolean isCancelled() {
		return cancelled;
	}

	@Override
	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}

	@Override
	public @NotNull HandlerList getHandlers() {
		return HANDLER_LIST;
	}

	public static HandlerList getHandlerList() {
		return HANDLER_LIST;
	}
}
