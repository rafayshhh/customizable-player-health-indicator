package io.github.rafayshhh.shhhplayerhealthindicators.client.mixin;

import io.github.rafayshhh.shhhplayerhealthindicators.client.health.HealthInfo;

public interface HealthRenderStateAccessor {
	HealthInfo shhh$getHealthInfo();
	void shhh$setHealthInfo(HealthInfo info);
}
