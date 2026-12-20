package de.linus.skyboost.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.linus.skyboost.SkyBoostClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * All settings of SkyBoost. Distances are in blocks; 0 disables the limit.
 * Stored in config/skyboost.json and editable in game with /skyboost.
 */
public final class SkyBoostConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("skyboost.json");

	public static SkyBoostConfig INSTANCE = new SkyBoostConfig();

	/** Master switch. */
	public boolean enabled = true;

	// --- Optimizations without any visible change ---
	/** Skip invisible armor stands that draw nothing: no equipment and no name tag on screen. */
	public boolean skipEmptyArmorStands = true;
	/** Skip block entities outside the field of view (vanilla only checks whole 16x16x16 sections). */
	public boolean frustumCullBlockEntities = true;
	/** No particle limits and no background FPS cap while RNG Drop FX plays an animation or records a clip. */
	public boolean rngDropFxCompat = true;

	// --- Entities ---
	/** Armor stands: SkyBlock holograms, NPC/mob name tags, decorations. 64 = vanilla name tag range. */
	public int armorStandDistance = 64;
	/** Dropped items on the ground. */
	public int itemDistance = 32;
	/** Item frames and glow item frames (hub/island decorations). */
	public int itemFrameDistance = 32;
	/** Experience orbs. */
	public int xpOrbDistance = 16;
	/** Falling blocks (e.g. ability effects). */
	public int fallingBlockDistance = 48;
	/** Other players. */
	public int playerDistance = 64;
	/** Every other entity (mobs, projectiles, ...). */
	public int otherEntityDistance = 0;

	// --- Block entities ---
	/** Player heads / skulls: thousands of them in the hub, dwarven mines and on islands. */
	public int skullDistance = 32;
	/** Signs and hanging signs. */
	public int signDistance = 24;
	/** Banners. */
	public int bannerDistance = 32;
	/** Chests and ender chests. */
	public int chestDistance = 32;

	// --- Particles ---
	/** Particles further away than this are not spawned. */
	public int particleDistance = 24;
	/** Percentage of particles that are kept (100 = all, 0 = none). */
	public int particleDensity = 100;

	// --- Framerate ---
	/** FPS cap while the game window is not focused (0 = off). */
	public int unfocusedFps = 20;

	public static void load() {
		if (Files.exists(PATH)) {
			try (Reader reader = Files.newBufferedReader(PATH)) {
				SkyBoostConfig loaded = GSON.fromJson(reader, SkyBoostConfig.class);
				if (loaded != null) {
					INSTANCE = loaded;
				}
			} catch (IOException | RuntimeException e) {
				SkyBoostClient.LOGGER.warn("Could not read {}, using defaults", PATH, e);
			}
		}
		INSTANCE.clamp();
		save();
	}

	public static void save() {
		try {
			Files.createDirectories(PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(PATH)) {
				GSON.toJson(INSTANCE, writer);
			}
		} catch (IOException e) {
			SkyBoostClient.LOGGER.warn("Could not write {}", PATH, e);
		}
	}

	public void clamp() {
		particleDensity = Math.clamp(particleDensity, 0, 100);
		unfocusedFps = Math.max(0, unfocusedFps);
	}

	/**
	 * Applies a preset to the distance and particle settings.
	 * sanft: only hides what is hard to see; ausgewogen: default; maximal: most FPS.
	 */
	public static boolean applyPreset(String name) {
		SkyBoostConfig c = new SkyBoostConfig();
		switch (name) {
			case "sanft" -> {
				c.itemDistance = 48;
				c.itemFrameDistance = 48;
				c.xpOrbDistance = 24;
				c.fallingBlockDistance = 64;
				c.playerDistance = 96;
				c.skullDistance = 48;
				c.signDistance = 32;
				c.bannerDistance = 48;
				c.chestDistance = 48;
				c.particleDistance = 32;
			}
			case "ausgewogen" -> {
			}
			case "maximal" -> {
				c.armorStandDistance = 32;
				c.itemDistance = 24;
				c.itemFrameDistance = 24;
				c.xpOrbDistance = 12;
				c.fallingBlockDistance = 32;
				c.playerDistance = 48;
				c.otherEntityDistance = 96;
				c.skullDistance = 24;
				c.signDistance = 16;
				c.bannerDistance = 24;
				c.chestDistance = 24;
				c.particleDistance = 20;
				c.particleDensity = 60;
				c.unfocusedFps = 10;
			}
			default -> {
				return false;
			}
		}
		c.enabled = INSTANCE.enabled;
		c.skipEmptyArmorStands = INSTANCE.skipEmptyArmorStands;
		c.frustumCullBlockEntities = INSTANCE.frustumCullBlockEntities;
		c.rngDropFxCompat = INSTANCE.rngDropFxCompat;
		INSTANCE = c;
		save();
		return true;
	}

	/** True if a squared distance exceeds a limit in blocks (limit 0 = unlimited). */
	public static boolean tooFar(double distanceSq, int limit) {
		return limit > 0 && distanceSq > (double) limit * limit;
	}
}
