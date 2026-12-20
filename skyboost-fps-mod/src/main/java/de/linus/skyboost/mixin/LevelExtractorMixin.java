package de.linus.skyboost.mixin;

import de.linus.skyboost.render.FrameState;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers this frame's culling frustum; block entities are extracted right after entities. */
@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
	@Inject(method = "extractVisibleEntities", at = @At("HEAD"))
	private void skyboost$captureFrustum(Camera camera, Frustum frustum, DeltaTracker deltaTracker,
			LevelRenderState state, CallbackInfo ci) {
		FrameState.frustum = frustum;
	}
}
