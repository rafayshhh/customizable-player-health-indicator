package io.github.rafayshhh.customizableplayerhealthindicator.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthInfo;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthTracker;
import io.github.rafayshhh.customizableplayerhealthindicator.client.render.HealthRenderStateAccessor;
import io.github.rafayshhh.customizableplayerhealthindicator.client.render.HealthRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin injecting into AvatarRenderer for Minecraft 26.3's RenderState pipeline.
 * Extracts player health data and submits custom overhead health indicators.
 */
@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {

	@Inject(
		method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
		at = @At("TAIL"),
		require = 0
	)
	private void onExtractRenderState(Avatar entity, AvatarRenderState state, float tickDelta, CallbackInfo ci) {
		if (CustomizableHealthConfig.get().enabled) {
			HealthInfo info = HealthTracker.extract(entity);
			((HealthRenderStateAccessor) state).cphi$setHealthInfo(info);
		} else {
			((HealthRenderStateAccessor) state).cphi$setHealthInfo(null);
		}
	}

	@Inject(
		method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
		at = @At("TAIL"),
		require = 0
	)
	private void onSubmitNameDisplay(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo ci) {
		HealthRenderer.render(state, poseStack, submitNodeCollector, cameraRenderState);
	}
}
