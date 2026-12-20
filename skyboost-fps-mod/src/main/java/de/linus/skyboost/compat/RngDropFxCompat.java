package de.linus.skyboost.compat;

import de.linus.skyboost.SkyBoostClient;
import net.fabricmc.loader.api.FabricLoader;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Optional bridge to RNG Drop FX (mod id "rngdropfx").
 *
 * While one of its drop animations, cutscenes or films plays, or while it records a clip,
 * SkyBoost must not thin out particles or cap the framerate: otherwise the effects would look
 * weaker and recorded clips would stutter. The other mod is reached by reflection, so SkyBoost
 * needs no compile-time dependency on it and keeps working if it is missing or changes.
 * The state is polled once per client tick, not per particle.
 */
public final class RngDropFxCompat {
	private static MethodHandle animationPlaying; // AnimationManager.INSTANCE.isPlaying()
	private static MethodHandle movieActive;      // MovieCamera.isActive()
	private static MethodHandle clipRecording;    // ClipRecorder.INSTANCE.status().recording()

	private static boolean loaded;
	private static volatile boolean showActive;
	private static volatile boolean recording;
	private static boolean errorLogged;

	private RngDropFxCompat() {
	}

	public static void init() {
		if (!FabricLoader.getInstance().isModLoaded("rngdropfx")) {
			return;
		}
		MethodHandles.Lookup lookup = MethodHandles.publicLookup();
		animationPlaying = instanceCall(lookup, "dev.rngdropfx.fx.AnimationManager", "isPlaying");
		movieActive = staticCall(lookup, "dev.rngdropfx.fx.MovieCamera", "isActive");
		clipRecording = clipRecordingHandle(lookup);
		loaded = animationPlaying != null || movieActive != null || clipRecording != null;
		SkyBoostClient.LOGGER.info("RNG Drop FX found, compatibility {}", loaded ? "active" : "not available (unknown version)");
	}

	/** Called once per client tick. */
	public static void tick() {
		if (!loaded) {
			return;
		}
		try {
			showActive = call(animationPlaying) || call(movieActive);
			recording = call(clipRecording);
		} catch (Throwable t) {
			loaded = false;
			showActive = false;
			recording = false;
			if (!errorLogged) {
				errorLogged = true;
				SkyBoostClient.LOGGER.warn("RNG Drop FX compatibility disabled", t);
			}
		}
	}

	public static boolean isLoaded() {
		return loaded;
	}

	/** True while an RNG Drop FX animation, cutscene or film is on screen (films run as animations too). */
	public static boolean showActive() {
		return showActive;
	}

	/** True while RNG Drop FX records a clip. */
	public static boolean recording() {
		return recording;
	}

	private static boolean call(MethodHandle handle) throws Throwable {
		return handle != null && (boolean) handle.invokeExact();
	}

	private static MethodHandle staticCall(MethodHandles.Lookup lookup, String className, String method) {
		try {
			Class<?> owner = Class.forName(className);
			return lookup.findStatic(owner, method, MethodType.methodType(boolean.class));
		} catch (ReflectiveOperationException | LinkageError e) {
			return null;
		}
	}

	/** Binds INSTANCE.method() of a singleton class into a no-arg handle. */
	private static MethodHandle instanceCall(MethodHandles.Lookup lookup, String className, String method) {
		try {
			Class<?> owner = Class.forName(className);
			Object instance = owner.getField("INSTANCE").get(null);
			return lookup.findVirtual(owner, method, MethodType.methodType(boolean.class)).bindTo(instance);
		} catch (ReflectiveOperationException | LinkageError e) {
			return null;
		}
	}

	private static MethodHandle clipRecordingHandle(MethodHandles.Lookup lookup) {
		try {
			Class<?> recorder = Class.forName("dev.rngdropfx.clips.ClipRecorder");
			Class<?> status = Class.forName("dev.rngdropfx.clips.ClipRecorder$Status");
			Object instance = recorder.getField("INSTANCE").get(null);
			MethodHandle getStatus = lookup.findVirtual(recorder, "status", MethodType.methodType(status)).bindTo(instance);
			MethodHandle isRecording = lookup.findVirtual(status, "recording", MethodType.methodType(boolean.class));
			return MethodHandles.filterReturnValue(getStatus, isRecording);
		} catch (ReflectiveOperationException | LinkageError e) {
			return null;
		}
	}
}
