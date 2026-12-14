package com.palmergames.bukkit.towny.event.town;

import com.palmergames.bukkit.towny.object.Town;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.Nullable;

/**
 * Event called whenever the town's *national* map border colour is being retrieved.
 */
public class TownMapBorderColourNationalCalculationEvent extends Event {
	private static final HandlerList handlers = new HandlerList();

	private final Town town;
	private String mapBorderColorHexCode;

	public TownMapBorderColourNationalCalculationEvent(Town town, String mapBorderColorHexCode) {
		super(!Bukkit.getServer().isPrimaryThread());
		this.town = town;
		this.mapBorderColorHexCode = mapBorderColorHexCode;
	}

	public Town getTown() {
		return town;
	}

	@Nullable
	public String getMapBorderColorHexCode() {
		return mapBorderColorHexCode;
	}

	public void setMapBorderColorHexCode(String mapBorderColorHexCode) {
		this.mapBorderColorHexCode = mapBorderColorHexCode;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
}
