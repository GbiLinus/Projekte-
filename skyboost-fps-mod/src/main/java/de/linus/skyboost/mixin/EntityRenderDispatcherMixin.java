package de.linus.skyboost.mixin;

import de.linus.skyboost.config.SkyBoostConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skips rendering of distant entities, per entity kind. */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private <E extends Entity> void skyboost$cullDistant(E entity, Frustum frustum, double camX, double camY, double camZ,
			CallbackInfoReturnable<Boolean> cir) {
		SkyBoostConfig cfg = SkyBoostConfig.INSTANCE;
		if (!cfg.enabled || entity.isCurrentlyGlowing()) {
			return; // glowing entities are highlights (e.g. quests, slayer bosses): always show
		}
		Minecraft mc = Minecraft.getInstance();
		if (entity == mc.getCameraEntity() || entity == mc.player) {
			return;
		}

		int limit;
		if (entity instanceof ArmorStand) {
			limit = cfg.armorStandDistance;
		} else if (entity instanceof ItemEntity) {
			limit = cfg.itemDistance;
		} else if (entity instanceof ItemFrame) {
			limit = cfg.itemFrameDistance;
		} else if (entity instanceof ExperienceOrb) {
			limit = cfg.xpOrbDistance;
		} else if (entity instanceof FallingBlockEntity) {
			limit = cfg.fallingBlockDistance;
		} else if (entity instanceof Player) {
			limit = cfg.playerDistance;
		} else {
			limit = cfg.otherEntityDistance;
		}

		if (SkyBoostConfig.tooFar(entity.distanceToSqr(camX, camY, camZ), limit)) {
			cir.setReturnValue(false);
		}
	}
}
