package io.github.rafayshhh.shhhplayerhealthindicators.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.rafayshhh.shhhplayerhealthindicators.client.config.IndicatorPosition;
import io.github.rafayshhh.shhhplayerhealthindicators.client.config.ShhhHealthConfig;
import io.github.rafayshhh.shhhplayerhealthindicators.client.health.HealthComponentBuilder;
import io.github.rafayshhh.shhhplayerhealthindicators.client.health.HealthInfo;
import io.github.rafayshhh.shhhplayerhealthindicators.client.mixin.HealthRenderStateAccessor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;

/**
 * Renders the player health indicator in 3D world space using native billboarded submitNameTag.
 */
public class HealthRenderer {
	// Standard line height translation multiplier in Minecraft nameplate rendering
	private static final float LINE_HEIGHT_OFFSET = 9.0f * 1.15f * 0.025f;

	public static void render(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
		ShhhHealthConfig config = ShhhHealthConfig.get();
		if (!config.enabled) {
			return;
		}

		if (state.nameTagAttachment == null) {
			return;
		}

		// Distance cutoff check
		float maxDist = config.maxDistance;
		if (state.distanceToCameraSq > (maxDist * maxDist)) {
			return;
		}

		// Sneaking stealth check
		if (config.hideWhenSneaking && state.isDiscrete) {
			return;
		}

		// Retrieve extracted health
		if (!(state instanceof HealthRenderStateAccessor accessor)) {
			return;
		}
		HealthInfo info = accessor.shhh$getHealthInfo();
		if (info == null) {
			return;
		}

		Component healthText = HealthComponentBuilder.build(info, config.preset, config);
		if (healthText.getString().isEmpty()) {
			return;
		}

		poseStack.pushPose();

		int yOffset = state.showExtraEars ? -10 : 0;

		// Calculate vertical offset relative to name tag
		if (config.position == IndicatorPosition.ABOVE_NAME) {
			float extraY = (state.scoreText != null ? 2 : 1) * LINE_HEIGHT_OFFSET;
			poseStack.translate(0.0f, extraY, 0.0f);
		} else {
			float extraY = -LINE_HEIGHT_OFFSET;
			poseStack.translate(0.0f, extraY, 0.0f);
		}

		submitNodeCollector.submitNameTag(
			poseStack,
			state.nameTagAttachment,
			yOffset,
			healthText,
			!state.isDiscrete,
			state.lightCoords,
			cameraRenderState
		);

		poseStack.popPose();
	}
}
