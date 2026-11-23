package io.github.rafayshhh.shhhplayerhealthindicators.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.rafayshhh.shhhplayerhealthindicators.ShhhPlayerHealthIndicators;
import io.github.rafayshhh.shhhplayerhealthindicators.client.config.ShhhHealthConfig;
import io.github.rafayshhh.shhhplayerhealthindicators.client.gui.ShhhHealthConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Main client entrypoint for Shhh Player Health Indicators.
 * Handles keybinding registration, tick event consumption, and user feedback.
 */
public class ShhhPlayerHealthIndicatorsClient implements ClientModInitializer {
	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(ShhhPlayerHealthIndicators.MOD_ID, "main")
	);

	// Keybind 1: Toggle Health Indicators ON/OFF (Default: F12)
	public static final KeyMapping TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
		new KeyMapping(
			"key.shhh-player-health-indicators.toggle",
			InputConstants.KEY_F12,
			KEY_CATEGORY
		)
	);

	// Keybind 2: Open Settings Screen (Default: 0)
	public static final KeyMapping SETTINGS_KEY = KeyMappingHelper.registerKeyMapping(
		new KeyMapping(
			"key.shhh-player-health-indicators.settings",
			InputConstants.KEY_0,
			KEY_CATEGORY
		)
	);

	@Override
	public void onInitializeClient() {
		// 1. Initialize configuration from disk
		ShhhHealthConfig.load();

		// 2. Register tick listener for responsive keybind handling
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.gui.screen() != null) {
				return;
			}

			// Handle Toggle Key (F12)
			while (TOGGLE_KEY.consumeClick()) {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.enabled = !config.enabled;
				ShhhHealthConfig.save();

				Component feedback;
				if (config.enabled) {
					feedback = Component.translatable("shhh-player-health-indicators.feedback.enabled", config.preset.getDisplayName())
						.withStyle(ChatFormatting.GREEN);
				} else {
					feedback = Component.translatable("shhh-player-health-indicators.feedback.disabled")
						.withStyle(ChatFormatting.RED);
				}
				client.player.sendSystemMessage(feedback);
			}

			// Handle Open Settings Key (0)
			while (SETTINGS_KEY.consumeClick()) {
				client.gui.setScreen(new ShhhHealthConfigScreen(client.gui.screen()));
			}
		});

		ShhhPlayerHealthIndicators.LOGGER.info("Initialized {} (Fabric 26.3)", ShhhPlayerHealthIndicators.MOD_NAME);
	}
}
