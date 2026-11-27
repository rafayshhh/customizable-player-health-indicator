package io.github.rafayshhh.customizableplayerhealthindicator.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.rafayshhh.customizableplayerhealthindicator.CustomizablePlayerHealthIndicator;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HealthPreset;
import io.github.rafayshhh.customizableplayerhealthindicator.client.gui.CustomizableHealthConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Locale;

/**
 * Main client entrypoint for Customizable Player Health Indicator.
 * Handles keybinding registration, command registration, tick event consumption, and user feedback.
 */
public class CustomizablePlayerHealthIndicatorClient implements ClientModInitializer {
	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(CustomizablePlayerHealthIndicator.MOD_ID, "main")
	);

	// Keybind 1: Toggle Health Indicators ON/OFF (Default: F12)
	public static final KeyMapping TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
		new KeyMapping(
			"key.customizable-player-health-indicator.toggle",
			InputConstants.KEY_F12,
			KEY_CATEGORY
		)
	);

	// Keybind 2: Open Settings Screen (Default: 0)
	public static final KeyMapping SETTINGS_KEY = KeyMappingHelper.registerKeyMapping(
		new KeyMapping(
			"key.customizable-player-health-indicator.settings",
			InputConstants.KEY_0,
			KEY_CATEGORY
		)
	);

	@Override
	public void onInitializeClient() {
		// 1. Initialize configuration from disk
		CustomizableHealthConfig.load();

		// 2. Register client-side commands
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			registerCommands(dispatcher, "cphi");
			registerCommands(dispatcher, "healthindicators");
			registerCommands(dispatcher, "phi");
			registerCommands(dispatcher, "customhealth");
		});

		// 3. Register tick listener for responsive keybind handling
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.gui.screen() != null) {
				return;
			}

			// Handle Toggle Key (F12)
			while (TOGGLE_KEY.consumeClick()) {
				toggleEnabled(client);
			}

			// Handle Open Settings Key (0)
			while (SETTINGS_KEY.consumeClick()) {
				client.gui.setScreen(new CustomizableHealthConfigScreen(client.gui.screen()));
			}
		});

		CustomizablePlayerHealthIndicator.LOGGER.info("Initialized {} (Fabric 26.3)", CustomizablePlayerHealthIndicator.MOD_NAME);
	}

	private static void toggleEnabled(Minecraft client) {
		CustomizableHealthConfig config = CustomizableHealthConfig.get();
		config.enabled = !config.enabled;
		CustomizableHealthConfig.save();

		if (client.player != null) {
			Component feedback;
			if (config.enabled) {
				feedback = Component.translatable("customizable-player-health-indicator.feedback.enabled", config.preset.getDisplayName())
					.withStyle(ChatFormatting.GREEN);
			} else {
				feedback = Component.translatable("customizable-player-health-indicator.feedback.disabled")
					.withStyle(ChatFormatting.RED);
			}
			client.player.sendSystemMessage(feedback);
		}
	}

	private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, String commandName) {
		dispatcher.register(
			ClientCommands.literal(commandName)
				.executes(context -> {
					Minecraft client = context.getSource().getClient();
					client.schedule(() -> client.gui.setScreen(new CustomizableHealthConfigScreen(null)));
					return 1;
				})
				.then(
					ClientCommands.literal("config")
						.executes(context -> {
							Minecraft client = context.getSource().getClient();
							client.schedule(() -> client.gui.setScreen(new CustomizableHealthConfigScreen(null)));
							return 1;
						})
				)
				.then(
					ClientCommands.literal("toggle")
						.executes(context -> {
							CustomizableHealthConfig config = CustomizableHealthConfig.get();
							config.enabled = !config.enabled;
							CustomizableHealthConfig.save();

							Component feedback;
							if (config.enabled) {
								feedback = Component.translatable("customizable-player-health-indicator.feedback.enabled", config.preset.getDisplayName())
									.withStyle(ChatFormatting.GREEN);
							} else {
								feedback = Component.translatable("customizable-player-health-indicator.feedback.disabled")
									.withStyle(ChatFormatting.RED);
							}
							context.getSource().sendFeedback(feedback);
							return 1;
						})
				)
				.then(
					ClientCommands.literal("preset")
						.then(
							ClientCommands.argument("preset", StringArgumentType.word())
								.suggests((context, builder) -> {
									for (HealthPreset p : HealthPreset.values()) {
										builder.suggest(p.name().toLowerCase(Locale.ROOT));
									}
									return builder.buildFuture();
								})
								.executes(context -> {
									String rawPreset = StringArgumentType.getString(context, "preset");
									try {
										HealthPreset selected = HealthPreset.valueOf(rawPreset.toUpperCase(Locale.ROOT));
										CustomizableHealthConfig config = CustomizableHealthConfig.get();
										config.preset = selected;
										CustomizableHealthConfig.save();

										context.getSource().sendFeedback(
											Component.translatable("customizable-player-health-indicator.feedback.preset_changed", selected.getDisplayName())
												.withStyle(ChatFormatting.GREEN)
										);
										return 1;
									} catch (IllegalArgumentException e) {
										context.getSource().sendError(
											Component.translatable("customizable-player-health-indicator.command.invalid_preset", rawPreset)
												.withStyle(ChatFormatting.RED)
										);
										return 0;
									}
								})
						)
				)
				.then(
					ClientCommands.literal("help")
						.executes(context -> {
							context.getSource().sendFeedback(
								Component.translatable("customizable-player-health-indicator.command.help_header")
									.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
							);
							context.getSource().sendFeedback(
								Component.literal("/" + commandName + " - ").withStyle(ChatFormatting.YELLOW)
									.append(Component.translatable("customizable-player-health-indicator.command.help_open_gui").withStyle(ChatFormatting.WHITE))
							);
							context.getSource().sendFeedback(
								Component.literal("/" + commandName + " toggle - ").withStyle(ChatFormatting.YELLOW)
									.append(Component.translatable("customizable-player-health-indicator.command.help_toggle").withStyle(ChatFormatting.WHITE))
							);
							context.getSource().sendFeedback(
								Component.literal("/" + commandName + " preset <name> - ").withStyle(ChatFormatting.YELLOW)
									.append(Component.translatable("customizable-player-health-indicator.command.help_preset").withStyle(ChatFormatting.WHITE))
							);
							return 1;
						})
				)
		);
	}
}
