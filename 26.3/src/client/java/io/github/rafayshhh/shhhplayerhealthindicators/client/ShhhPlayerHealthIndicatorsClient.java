package io.github.rafayshhh.shhhplayerhealthindicators.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.rafayshhh.shhhplayerhealthindicators.ShhhPlayerHealthIndicators;
import io.github.rafayshhh.shhhplayerhealthindicators.client.config.HealthPreset;
import io.github.rafayshhh.shhhplayerhealthindicators.client.config.ShhhHealthConfig;
import io.github.rafayshhh.shhhplayerhealthindicators.client.gui.ShhhHealthConfigScreen;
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
 * Main client entrypoint for Shhh Player Health Indicators.
 * Handles keybinding registration, command registration, tick event consumption, and user feedback.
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

		// 2. Register client-side commands
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			registerCommands(dispatcher, "healthindicators");
			registerCommands(dispatcher, "phi");
			registerCommands(dispatcher, "shhhhealth");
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
				client.gui.setScreen(new ShhhHealthConfigScreen(client.gui.screen()));
			}
		});

		ShhhPlayerHealthIndicators.LOGGER.info("Initialized {} (Fabric 26.3)", ShhhPlayerHealthIndicators.MOD_NAME);
	}

	private static void toggleEnabled(Minecraft client) {
		ShhhHealthConfig config = ShhhHealthConfig.get();
		config.enabled = !config.enabled;
		ShhhHealthConfig.save();

		if (client.player != null) {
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
	}

	private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, String commandName) {
		dispatcher.register(
			ClientCommands.literal(commandName)
				.executes(context -> {
					Minecraft client = context.getSource().getClient();
					client.schedule(() -> client.gui.setScreen(new ShhhHealthConfigScreen(null)));
					return 1;
				})
				.then(
					ClientCommands.literal("config")
						.executes(context -> {
							Minecraft client = context.getSource().getClient();
							client.schedule(() -> client.gui.setScreen(new ShhhHealthConfigScreen(null)));
							return 1;
						})
				)
				.then(
					ClientCommands.literal("toggle")
						.executes(context -> {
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
										ShhhHealthConfig config = ShhhHealthConfig.get();
										config.preset = selected;
										ShhhHealthConfig.save();

										context.getSource().sendFeedback(
											Component.translatable("shhh-player-health-indicators.feedback.preset_changed", selected.getDisplayName())
												.withStyle(ChatFormatting.GREEN)
										);
										return 1;
									} catch (IllegalArgumentException e) {
										context.getSource().sendError(
											Component.translatable("shhh-player-health-indicators.command.invalid_preset", rawPreset)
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
								Component.translatable("shhh-player-health-indicators.command.help_header")
									.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
							);
							context.getSource().sendFeedback(
								Component.literal("/" + commandName + " - ").withStyle(ChatFormatting.YELLOW)
									.append(Component.translatable("shhh-player-health-indicators.command.help_open_gui").withStyle(ChatFormatting.WHITE))
							);
							context.getSource().sendFeedback(
								Component.literal("/" + commandName + " toggle - ").withStyle(ChatFormatting.YELLOW)
									.append(Component.translatable("shhh-player-health-indicators.command.help_toggle").withStyle(ChatFormatting.WHITE))
							);
							context.getSource().sendFeedback(
								Component.literal("/" + commandName + " preset <name> - ").withStyle(ChatFormatting.YELLOW)
									.append(Component.translatable("shhh-player-health-indicators.command.help_preset").withStyle(ChatFormatting.WHITE))
							);
							return 1;
						})
				)
		);
	}
}
