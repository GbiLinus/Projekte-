package de.linus.skyboost.mixin;

import de.linus.skyboost.config.SkyBoostConfig;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skips distant skulls, signs, banners and chests. Returning null is vanilla's own "do not render" signal. */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
	@Shadow
	private Vec3 cameraPos;

	@Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
	private <E extends BlockEntity, S extends BlockEntityRenderState> void skyboost$cullDistant(E blockEntity, float partialTicks,
			ModelFeatureRenderer.CrumblingOverlay crumbling, boolean offScreen, CallbackInfoReturnable<S> cir) {
		SkyBoostConfig cfg = SkyBoostConfig.INSTANCE;
		if (!cfg.enabled || cameraPos == null) {
			return;
		}

		int limit;
		if (blockEntity instanceof SkullBlockEntity) {
			limit = cfg.skullDistance;
		} else if (blockEntity instanceof SignBlockEntity) { // includes hanging signs
			limit = cfg.signDistance;
		} else if (blockEntity instanceof BannerBlockEntity) {
			limit = cfg.bannerDistance;
		} else if (blockEntity instanceof ChestBlockEntity || blockEntity instanceof EnderChestBlockEntity) {
			limit = cfg.chestDistance;
		} else {
			return;
		}

		BlockPos pos = blockEntity.getBlockPos();
		if (SkyBoostConfig.tooFar(cameraPos.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5), limit)) {
			cir.setReturnValue(null);
		}
	}
}
