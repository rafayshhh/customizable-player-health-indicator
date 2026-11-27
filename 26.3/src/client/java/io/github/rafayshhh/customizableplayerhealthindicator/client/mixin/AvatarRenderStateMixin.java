package io.github.rafayshhh.customizableplayerhealthindicator.client.mixin;

import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthInfo;
import io.github.rafayshhh.customizableplayerhealthindicator.client.render.HealthRenderStateAccessor;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements HealthRenderStateAccessor {
	@Unique
	private HealthInfo cphi$healthInfo;

	@Override
	public HealthInfo cphi$getHealthInfo() {
		return this.cphi$healthInfo;
	}

	@Override
	public void cphi$setHealthInfo(HealthInfo info) {
		this.cphi$healthInfo = info;
	}
}
