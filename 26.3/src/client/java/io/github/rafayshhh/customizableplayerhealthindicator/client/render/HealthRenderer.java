package io.github.rafayshhh.customizableplayerhealthindicator.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HealthPreset;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.IndicatorPosition;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthAnimator;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthComponentBuilder;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Renders the player health indicator in 3D world space using native billboarded submitNameTag.
 */
public class HealthRenderer {
	// Standard line height translation multiplier in Minecraft nameplate rendering
	private static final float LINE_HEIGHT_OFFSET = 9.0f * 1.15f * 0.025f;
	private static final Vec3 DEFAULT_PLAYER_ATTACHMENT = new Vec3(0.0, 1.8 + 0.5, 0.0);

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

		HealthInfo displayInfo = HealthAnimator.animate(accessor.cphi$getPlayerUuid(), info, config);
		List<Component> rows = HealthComponentBuilder.buildRows(displayInfo, config.preset, config);
		if (rows.isEmpty()) {
			return;
		}

		Vec3 attachment = state.nameTagAttachment;
		if (attachment == null) {
			attachment = Math.abs(state.boundingBoxHeight - 1.8f) < 0.001f
				? DEFAULT_PLAYER_ATTACHMENT
				: new Vec3(0.0, state.boundingBoxHeight + 0.5, 0.0);
		}

		int yOffset = state.showExtraEars ? -10 : 0;

		float scaleX = Float.isFinite(config.indicatorScale) ? Math.clamp(config.indicatorScale, 0.5f, 2.0f) : 1.0f;
		float barHeightScale = (config.preset == HealthPreset.BAR && Float.isFinite(config.barHeight))
			? Math.clamp(config.barHeight, 0.5f, 2.0f)
			: 1.0f;
		float scaleY = scaleX * barHeightScale;

		// Calculate vertical offset relative to name tag
		float extraY = 0.0f;
		if (state.nameTag != null || state.scoreText != null) {
			if (config.position == IndicatorPosition.ABOVE_NAME) {
				extraY = (state.scoreText != null && state.nameTag != null ? 2 : 1) * LINE_HEIGHT_OFFSET;
			} else {
				extraY = -LINE_HEIGHT_OFFSET * scaleY;
			}
		}

		for (int i = 0; i < rows.size(); i++) {
			Component rowText = rows.get(i);

			poseStack.pushPose();

			float rowY = extraY + (config.position == IndicatorPosition.ABOVE_NAME ? i : -i) * LINE_HEIGHT_OFFSET * scaleY;
			if (rowY != 0.0f) {
				poseStack.translate(0.0f, rowY, 0.0f);
			}

			if (scaleX != 1.0f || scaleY != 1.0f) {
				poseStack.translate((float) attachment.x, (float) attachment.y, (float) attachment.z);
				poseStack.scale(scaleX, scaleY, scaleX);
				poseStack.translate((float) -attachment.x, (float) -attachment.y, (float) -attachment.z);
			}

			submitNodeCollector.submitNameTag(
				poseStack,
				attachment,
				yOffset,
				rowText,
				!state.isDiscrete,
				state.lightCoords,
				cameraRenderState
			);

			poseStack.popPose();
		}
	}
}
