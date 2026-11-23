package io.github.rafayshhh.shhhplayerhealthindicators.client.mixin;

import io.github.rafayshhh.shhhplayerhealthindicators.client.health.HealthInfo;
import io.github.rafayshhh.shhhplayerhealthindicators.client.render.HealthRenderStateAccessor;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements HealthRenderStateAccessor {
	@Unique
	private HealthInfo shhh$healthInfo;

	@Override
	public HealthInfo shhh$getHealthInfo() {
		return this.shhh$healthInfo;
	}

	@Override
	public void shhh$setHealthInfo(HealthInfo info) {
		this.shhh$healthInfo = info;
	}
}
