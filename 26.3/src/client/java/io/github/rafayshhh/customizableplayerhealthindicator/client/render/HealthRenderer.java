package io.github.rafayshhh.customizableplayerhealthindicator.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.IndicatorPosition;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthComponentBuilder;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/**
 * Renders the player health indicator in 3D world space using native billboarded submitNameTag.
 */
public class HealthRenderer {
	// Standard line height translation multiplier in Minecraft nameplate rendering
	private static final float LINE_HEIGHT_OFFSET = 9.0f * 1.15f * 0.025f;

	public static void render(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
		CustomizableHealthConfig config = CustomizableHealthConfig.get();
		if (!config.enabled) {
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
		HealthInfo info = accessor.cphi$getHealthInfo();
		if (info == null) {
			return;
		}

		Component healthText = HealthComponentBuilder.build(info, config.preset, config);
		if (healthText.getString().isEmpty()) {
			return;
		}

		Vec3 attachment = state.nameTagAttachment != null 
			? state.nameTagAttachment 
			: new Vec3(0.0, state.boundingBoxHeight + 0.5, 0.0);

		poseStack.pushPose();

		int yOffset = state.showExtraEars ? -10 : 0;

		// Calculate vertical offset relative to name tag
		float extraY = 0.0f;
		if (state.nameTag != null || state.scoreText != null) {
			if (config.position == IndicatorPosition.ABOVE_NAME) {
				extraY = (state.scoreText != null && state.nameTag != null ? 2 : 1) * LINE_HEIGHT_OFFSET;
			} else {
				extraY = -LINE_HEIGHT_OFFSET;
			}
		}

		if (extraY != 0.0f) {
			poseStack.translate(0.0f, extraY, 0.0f);
		}

		submitNodeCollector.submitNameTag(
			poseStack,
			attachment,
			yOffset,
			healthText,
			!state.isDiscrete,
			state.lightCoords,
			cameraRenderState
		);

		poseStack.popPose();
	}
}
