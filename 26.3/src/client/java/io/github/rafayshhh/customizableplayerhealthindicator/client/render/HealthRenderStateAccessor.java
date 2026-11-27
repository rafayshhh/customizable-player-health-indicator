package io.github.rafayshhh.customizableplayerhealthindicator.client.render;

import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthInfo;

/**
 * Duck-typing interface injected onto AvatarRenderState.
 * Kept outside of the mixin package to comply with SpongePowered Mixin classloader restrictions.
 */
public interface HealthRenderStateAccessor {
	HealthInfo cphi$getHealthInfo();
	void cphi$setHealthInfo(HealthInfo info);
}
