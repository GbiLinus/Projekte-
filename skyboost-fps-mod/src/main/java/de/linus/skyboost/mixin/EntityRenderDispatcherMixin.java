package de.linus.skyboost.mixin;

import de.linus.skyboost.config.SkyBoostConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skips rendering of distant entities, per entity kind, and of armor stands that draw nothing. */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
	/** Vanilla draws name tags only within 64 blocks. */
	@Unique
	private static final double NAME_TAG_RANGE_SQ = 64.0 * 64.0;

	@Unique
	private static final EquipmentSlot[] SLOTS = EquipmentSlot.values();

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

		double distanceSq = entity.distanceToSqr(camX, camY, camZ);
		int limit;
		if (entity instanceof ArmorStand stand) {
			if (cfg.skipEmptyArmorStands && skyboost$drawsNothing(stand, mc, distanceSq)) {
				cir.setReturnValue(false);
				return;
			}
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

		if (SkyBoostConfig.tooFar(distanceSq, limit)) {
			cir.setReturnValue(false);
		}
	}

	/**
	 * An invisible armor stand without equipment shows at most its name tag. SkyBlock spawns many of them
	 * (hit boxes, markers, hologram lines). If no name tag would be drawn either, rendering it costs time
	 * and puts nothing on screen.
	 */
	@Unique
	private static boolean skyboost$drawsNothing(ArmorStand stand, Minecraft mc, double distanceSq) {
		if (!stand.isInvisible()) {
			return false;
		}
		for (EquipmentSlot slot : SLOTS) {
			if (stand.hasItemInSlot(slot)) {
				return false;
			}
		}
		if (!stand.hasCustomName() || distanceSq >= NAME_TAG_RANGE_SQ) {
			return true;
		}
		return !stand.isCustomNameVisible() && mc.crosshairPickEntity != stand;
	}
}
