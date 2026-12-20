package de.linus.skyboost.mixin;

import de.linus.skyboost.compat.RngDropFxCompat;
import de.linus.skyboost.config.SkyBoostConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Drops distant particles and thins out the rest. createParticle may return null in vanilla too.
 * Paused while RNG Drop FX shows an animation, so its drop effects stay complete.
 */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
	@Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
	private void skyboost$limitParticles(ParticleOptions options, double x, double y, double z,
			double xSpeed, double ySpeed, double zSpeed, CallbackInfoReturnable<Particle> cir) {
		SkyBoostConfig cfg = SkyBoostConfig.INSTANCE;
		if (!cfg.enabled || (cfg.rngDropFxCompat && RngDropFxCompat.showActive())) {
			return;
		}
		if (cfg.particleDensity < 100 && ThreadLocalRandom.current().nextInt(100) >= cfg.particleDensity) {
			cir.setReturnValue(null);
			return;
		}
		if (cfg.particleDistance > 0) {
			Vec3 cam = Minecraft.getInstance().gameRenderer.mainCamera().position();
			if (SkyBoostConfig.tooFar(cam.distanceToSqr(x, y, z), cfg.particleDistance)) {
				cir.setReturnValue(null);
			}
		}
	}
}
