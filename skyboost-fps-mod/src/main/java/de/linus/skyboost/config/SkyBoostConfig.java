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

	// --- Entities ---
	/** Armor stands: SkyBlock holograms, NPC/mob name tags, decorations. */
	public int armorStandDistance = 48;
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
	public int particleDensity = 60;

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

	/** True if a squared distance exceeds a limit in blocks (limit 0 = unlimited). */
	public static boolean tooFar(double distanceSq, int limit) {
		return limit > 0 && distanceSq > (double) limit * limit;
	}
}
