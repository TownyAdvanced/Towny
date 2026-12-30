package com.palmergames.bukkit.towny.tasks;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.bukkit.NamespacedKey;

import com.palmergames.bukkit.towny.Towny;
import com.palmergames.bukkit.towny.TownySettings;

public class CooldownTimerTask extends TownyTimerTask {
	
	private static final Map<String, Long> COOLDOWNS = new ConcurrentHashMap<>();
	private static final Map<String, Integer> COOLDOWNTYPE_SECONDS = new ConcurrentHashMap<>();
	static int pvpCooldown = TownySettings.getPVPCoolDownTime();
	static int neutralityCooldown = TownySettings.getPeacefulCoolDownTime();
	static int teleportCooldown = TownySettings.getSpawnCooldownTime();
	static int townDeleteCooldown = TownySettings.getTownDeleteCoolDownTime();
	static int townBlockUnclaimCooldown = TownySettings.getTownUnclaimCoolDownTime();
	static int outlawWarningCooldown = TownySettings.getOutlawWarningMessageCooldown();
	static int residentOutlawedCooldown = TownySettings.getResidentOutlawWarningMessageCooldown();
	static int nationMergeCooldown = TownySettings.getNationMergeRequestCooldown();
	static int townMergeCooldown = TownySettings.getTownMergeRequestCooldown();

	static {
		TownySettings.addReloadListener(NamespacedKey.fromString("towny:cooldownTimerTask"), config -> readCooldownsFromConfig());
	}

	public static void initialize() {
		readCooldownsFromConfig();
	}

	private static void readCooldownsFromConfig() {
		COOLDOWNTYPE_SECONDS.clear();
		pvpCooldown = TownySettings.getPVPCoolDownTime();
		neutralityCooldown = TownySettings.getPeacefulCoolDownTime();
		teleportCooldown = TownySettings.getSpawnCooldownTime();
		townDeleteCooldown = TownySettings.getTownDeleteCoolDownTime();
		townBlockUnclaimCooldown = TownySettings.getTownUnclaimCoolDownTime();
		outlawWarningCooldown = TownySettings.getOutlawWarningMessageCooldown();
		residentOutlawedCooldown = TownySettings.getResidentOutlawWarningMessageCooldown();
		nationMergeCooldown = TownySettings.getNationMergeRequestCooldown();
		townMergeCooldown = TownySettings.getTownMergeRequestCooldown();
		COOLDOWNTYPE_SECONDS.put("PVP", pvpCooldown);
		COOLDOWNTYPE_SECONDS.put("NEUTRALITY", neutralityCooldown);
		COOLDOWNTYPE_SECONDS.put("TELEPORT", teleportCooldown);
		COOLDOWNTYPE_SECONDS.put("TOWN_RENAME", 60);
		COOLDOWNTYPE_SECONDS.put("TOWN_DELETE", townDeleteCooldown);
		COOLDOWNTYPE_SECONDS.put("OUTLAW_WARNING", townBlockUnclaimCooldown);
		COOLDOWNTYPE_SECONDS.put("RESIDENT_OUTLAWED", residentOutlawedCooldown);
		COOLDOWNTYPE_SECONDS.put("RESIDENT_UNOUTLAWED", residentOutlawedCooldown);
		COOLDOWNTYPE_SECONDS.put("NATION_MERGE", nationMergeCooldown);
		COOLDOWNTYPE_SECONDS.put("TOWN_MERGE", townMergeCooldown);
	}

	public enum CooldownType{
		PVP(pvpCooldown),
		NEUTRALITY(neutralityCooldown),
		TELEPORT(teleportCooldown),
		TOWN_RENAME(60),
		TOWN_DELETE(townDeleteCooldown),
		TOWNBLOCK_UNCLAIM(townBlockUnclaimCooldown),
		OUTLAW_WARNING(outlawWarningCooldown),
		RESIDENT_OUTLAWED(residentOutlawedCooldown),
		RESIDENT_UNOUTLAWED(residentOutlawedCooldown),
		NATION_MERGE(nationMergeCooldown),
		TOWN_MERGE(townMergeCooldown);
		
		private final int seconds;
		
		
		/**
		 * @deprecated since 0.103.3.3, Towny no longer reads the seconds from the enum.
		 * @return int representing the seconds of cooldown for the CoolDownType.
		 */
		@Deprecated()
		@SuppressWarnings("unused")
		private int getSeconds() {
			return seconds;
		}

		CooldownType(int seconds) {
			this.seconds = seconds;
		}
		
	}

	public CooldownTimerTask(Towny plugin) {
		super(plugin);
	}

	@Override
	public void run() {
		long currentTime = System.currentTimeMillis();

		COOLDOWNS.entrySet().removeIf(entry -> entry.getValue() <= currentTime);
	}
	
	public static void addCooldownTimer(String object, CooldownType type) {
		addCooldownTimer(object, type.name(), COOLDOWNTYPE_SECONDS.get(type.name()));
	}

	public static void addCooldownTimer(String object, String cooldownTypeName, int coolDownSeconds) {
		COOLDOWNS.put(key(object, cooldownTypeName), getCooldownEndTime(coolDownSeconds));
	}

	public static boolean hasCooldown(String object, CooldownType type) {
		return hasCooldown(object, type.name().toLowerCase(Locale.ROOT));
	}

	public static boolean hasCooldown(String object, String cooldownTypeName) {
		final Long endTime = COOLDOWNS.get(key(object, cooldownTypeName));
		if (endTime == null)
			return false;
		
		return endTime > System.currentTimeMillis();
	}

	public static int getCooldownRemaining(String object, CooldownType type) {
		return getCooldownRemaining(object, type.name().toLowerCase(Locale.ROOT));
	}

	public static int getCooldownRemaining(String object, String cooldownTypeName) {
		return getSecondsRemaining(key(object, cooldownTypeName));
	}

	private static String key(String object, String cooldownTypeName) {
		final String key = object + ":" + cooldownTypeName.toLowerCase(Locale.ROOT);
		
		if (key.length() > 200)
			throw new IllegalArgumentException("Cooldown key length cannot exceed 200 characters, got '" + key + "'.");
		
		return key;
	}

	private static long getCooldownEndTime(int coolDownSeconds) {
		return System.currentTimeMillis() + (coolDownSeconds * 1000L);
	}

	private static int getSecondsRemaining(String key) {
		final Long endTime = COOLDOWNS.get(key);
		if (endTime == null)
			return 0;
		
		return (int) TimeUnit.MILLISECONDS.toSeconds(endTime - System.currentTimeMillis());
	}

	public static Map<String, Long> getCooldowns() {
		return COOLDOWNS;
	}
}
