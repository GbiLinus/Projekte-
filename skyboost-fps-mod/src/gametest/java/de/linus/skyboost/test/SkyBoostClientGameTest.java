package de.linus.skyboost.test;

import de.linus.skyboost.compat.RngDropFxCompat;
import de.linus.skyboost.config.SkyBoostConfig;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

/** Loads a world with SkyBlock-like clutter and checks what SkyBoost hides and what it keeps. */
public class SkyBoostClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();
			var server = singleplayer.getServer();
			server.runCommand("time set noon");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("tp @a 0 100 0 0 0");
			server.runCommand("fill -6 98 -6 6 98 30 minecraft:stone");
			// In front of the player: blocks with block entities that must stay visible.
			server.runCommand("setblock 0 99 4 minecraft:chest");
			server.runCommand("setblock 1 99 4 minecraft:player_head");
			server.runCommand("setblock -1 99 4 minecraft:oak_sign");
			server.runCommand("setblock 2 99 4 minecraft:white_banner");
			// Armor stands: an empty invisible one draws nothing, the others draw something.
			server.runCommand("summon minecraft:armor_stand 0 99 6 {Invisible:1b}");
			server.runCommand("summon minecraft:armor_stand 1 99 6 {Invisible:1b,CustomNameVisible:1b,CustomName:\"Hologram\"}");
			server.runCommand("summon minecraft:armor_stand -1 99 6");
			context.waitTicks(40);
			singleplayer.getConnection().waitForChunksRender();

			boolean emptyHidden = !rendersAt(context, 0.5);
			boolean namedShown = rendersAt(context, 1.5);
			boolean visibleShown = rendersAt(context, -0.5);
			check(emptyHidden, "empty invisible armor stand should be skipped");
			check(namedShown, "invisible armor stand with visible name must render");
			check(visibleShown, "normal armor stand must render");

			context.takeScreenshot("skyboost-world");

			// Particle limiter: density 0 keeps nothing, density 100 keeps everything (vanilla).
			int withAll = spawnParticles(context, 100);
			int withNone = spawnParticles(context, 0);
			check(withAll > 0, "particles must spawn at density 100, got " + withAll);
			check(withNone == 0, "no particles at density 0, got " + withNone);
			SkyBoostConfig.INSTANCE.particleDensity = 100;

			// With RNG Drop FX: while its animation plays, SkyBoost must not limit particles.
			int duringAnimation = -1;
			if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("rngdropfx")) {
				context.runOnClient(mc -> startRngAnimation());
				context.waitTicks(5);
				check(RngDropFxCompat.showActive(), "RNG Drop FX animation should be detected");
				context.takeScreenshot("skyboost-rng-animation");
				duringAnimation = spawnParticles(context, 0);
				check(duringAnimation == 200, "particles must not be limited during an RNG animation, got " + duringAnimation);
				SkyBoostConfig.INSTANCE.particleDensity = 100;
				context.runOnClient(mc -> stopRngAnimation());
				context.waitTicks(5);
				check(!RngDropFxCompat.showActive(), "RNG Drop FX animation should be over");
			}

			context.waitTicks(20);
			System.out.println("[SkyBoostTest] OK emptyHidden=" + emptyHidden + " namedShown=" + namedShown
					+ " visibleShown=" + visibleShown + " particles100=" + withAll + " particles0=" + withNone
					+ " particlesDuringRngAnimation=" + duringAnimation);
		}
	}

	/** Whether the armor stand standing at block column x (z = 6) would be rendered. */
	private static boolean rendersAt(ClientGameTestContext context, double x) {
		return context.computeOnClient(mc -> {
			Entity target = null;
			for (Entity e : mc.level.entitiesForRendering()) {
				if (e instanceof ArmorStand && Math.abs(e.getX() - x) < 0.1 && Math.abs(e.getZ() - 6.5) < 0.1) {
					target = e;
				}
			}
			check(target != null, "armor stand at x=" + x + " not found on client");
			Frustum frustum = new Frustum(mc.gameRenderer.mainCamera().getCullFrustum());
			Vec3 cam = mc.gameRenderer.mainCamera().position();
			frustum.prepare(cam.x, cam.y, cam.z);
			return mc.getEntityRenderDispatcher().shouldRender(target, frustum, cam.x, cam.y, cam.z);
		});
	}

	private static int spawnParticles(ClientGameTestContext context, int density) {
		context.runOnClient(mc -> {
			mc.particleEngine.clearParticles();
			SkyBoostConfig.INSTANCE.particleDensity = density;
			for (int i = 0; i < 200; i++) {
				mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.FLAME, 0.5, 100.5, 3 + i * 0.001, 0, 0, 0);
			}
		});
		context.waitTick();
		return context.computeOnClient(mc -> countParticles(mc));
	}

	/** Plays the Phoenix animation of RNG Drop FX through its own API (reflection: no compile dependency). */
	private static void startRngAnimation() {
		try {
		Class<?> eventClass = Class.forName("dev.rngdropfx.detect.DropEvent");
		var sample = Class.forName("dev.rngdropfx.command.RngCommands").getDeclaredMethod("phoenixSample");
		sample.setAccessible(true);
		Object event = sample.invoke(null);
		Class<?> manager = Class.forName("dev.rngdropfx.fx.AnimationManager");
		Object instance = manager.getField("INSTANCE").get(null);
		manager.getMethod("triggerPhoenix", eventClass, int.class).invoke(instance, event, 1);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("could not start RNG Drop FX animation", e);
		}
	}

	private static void stopRngAnimation() {
		try {
		Class<?> manager = Class.forName("dev.rngdropfx.fx.AnimationManager");
		Object instance = manager.getField("INSTANCE").get(null);
		manager.getMethod("clear").invoke(instance);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("could not stop RNG Drop FX animation", e);
		}
	}

	private static int countParticles(Minecraft mc) {
		// Format: "<group> <size> <group> <size> ... T<total>" (the total sits after the letter T).
		String text = mc.particleEngine.countParticles();
		System.out.println("[SkyBoostTest] particles: " + text + " rngShow=" + RngDropFxCompat.showActive()
				+ " rngRec=" + RngDropFxCompat.recording());
		return Integer.parseInt(text.substring(text.lastIndexOf('T') + 1).trim());
	}

	private static void check(boolean ok, String message) {
		if (!ok) {
			throw new AssertionError(message);
		}
	}
}
