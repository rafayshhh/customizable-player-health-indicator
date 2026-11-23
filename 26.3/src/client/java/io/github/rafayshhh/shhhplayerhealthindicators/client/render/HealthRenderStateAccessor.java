package io.github.rafayshhh.shhhplayerhealthindicators.client.render;

import io.github.rafayshhh.shhhplayerhealthindicators.client.health.HealthInfo;

/**
 * Duck-typing interface injected onto AvatarRenderState.
 * Kept outside of the mixin package to comply with SpongePowered Mixin classloader restrictions.
 */
public interface HealthRenderStateAccessor {
	HealthInfo shhh$getHealthInfo();
	void shhh$setHealthInfo(HealthInfo info);
}
