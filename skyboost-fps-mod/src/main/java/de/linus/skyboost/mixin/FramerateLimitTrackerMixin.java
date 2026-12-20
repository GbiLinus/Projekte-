package de.linus.skyboost.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import de.linus.skyboost.config.SkyBoostConfig;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Caps the framerate while the window is in the background (vanilla only does so when minimized). */
@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
	private void skyboost$capWhenUnfocused(CallbackInfoReturnable<Integer> cir) {
		SkyBoostConfig cfg = SkyBoostConfig.INSTANCE;
		if (cfg.enabled && cfg.unfocusedFps > 0 && !minecraft.isWindowActive()) {
			cir.setReturnValue(Math.min(cir.getReturnValueI(), cfg.unfocusedFps));
		}
	}
}
