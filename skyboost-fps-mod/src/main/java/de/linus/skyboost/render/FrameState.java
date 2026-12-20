package de.linus.skyboost.render;

import net.minecraft.client.renderer.culling.Frustum;

/** Per-frame render data shared between mixins. Only touched on the render thread. */
public final class FrameState {
	/** The frustum vanilla uses to cull entities in the current frame, or null before the first frame. */
	public static Frustum frustum;

	private FrameState() {
	}
}
