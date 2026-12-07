package io.github.rafayshhh.customizableplayerhealthindicator.client.render;

import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthInfo;

import java.util.UUID;

/**
 * Duck-typing interface injected onto AvatarRenderState.
 * Kept outside of the mixin package to comply with SpongePowered Mixin classloader restrictions.
 */
public interface HealthRenderStateAccessor {
	HealthInfo cphi$getHealthInfo();
	void cphi$setHealthInfo(HealthInfo info);
	UUID cphi$getPlayerUuid();
	void cphi$setPlayerUuid(UUID uuid);
}
