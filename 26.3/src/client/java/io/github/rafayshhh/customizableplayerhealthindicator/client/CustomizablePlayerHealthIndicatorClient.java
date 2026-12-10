package io.github.rafayshhh.customizableplayerhealthindicator.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.rafayshhh.customizableplayerhealthindicator.CustomizablePlayerHealthIndicator;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HealthPreset;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HeartTextureStyle;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.IndicatorPosition;
import io.github.rafayshhh.customizableplayerhealthindicator.client.gui.CustomizableHealthConfigScreen;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthAnimator;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthComponentBuilder;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthTracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Main client entrypoint for Customizable Player Health Indicator.
 * Handles keybinding registration, comprehensive command registration, tick event consumption, and user feedback.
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

		// 4. Register cache lifecycle cleanup hooks
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			HealthTracker.clearCache();
			HealthAnimator.clearCache();
			HealthComponentBuilder.clearCache();
		});

		ClientEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
			if (entity instanceof Avatar) {
				HealthTracker.evict(entity.getUUID());
				HealthAnimator.evict(entity.getUUID());
			}
		});

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			HealthTracker.clearCache();
			HealthAnimator.clearCache();
			HealthComponentBuilder.clearCache();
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

	private static void openGui(FabricClientCommandSource source) {
		Minecraft client = source.getClient();
		client.schedule(() -> client.gui.setScreen(new CustomizableHealthConfigScreen(null)));
	}

	private static Component formatStatus(boolean status) {
		return status ? Component.literal("ON").withStyle(ChatFormatting.GREEN) : Component.literal("OFF").withStyle(ChatFormatting.RED);
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> createToggleSubcommand(
		String name,
		String translationKey,
		Consumer<CustomizableHealthConfig> toggler,
		BiConsumer<CustomizableHealthConfig, Boolean> setter,
		Predicate<CustomizableHealthConfig> getter
	) {
		return ClientCommands.literal(name)
			.executes(context -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				toggler.accept(config);
				CustomizableHealthConfig.save();
				boolean newVal = getter.test(config);
				context.getSource().sendFeedback(
					Component.translatable(translationKey, formatStatus(newVal))
				);
				return 1;
			})
			.then(
				ClientCommands.argument("state", StringArgumentType.word())
					.suggests((context, builder) -> {
						builder.suggest("on");
						builder.suggest("off");
						builder.suggest("toggle");
						return builder.buildFuture();
					})
					.executes(context -> {
						String state = StringArgumentType.getString(context, "state").toLowerCase(Locale.ROOT);
						CustomizableHealthConfig config = CustomizableHealthConfig.get();
						boolean newVal;
						if ("on".equals(state) || "true".equals(state)) {
							newVal = true;
							setter.accept(config, true);
						} else if ("off".equals(state) || "false".equals(state)) {
							newVal = false;
							setter.accept(config, false);
						} else if ("toggle".equals(state)) {
							toggler.accept(config);
							newVal = getter.test(config);
						} else {
							context.getSource().sendError(
								Component.translatable("customizable-player-health-indicator.command.invalid_toggle_state", state)
									.withStyle(ChatFormatting.RED)
							);
							return 0;
						}
						CustomizableHealthConfig.save();
						context.getSource().sendFeedback(
							Component.translatable(translationKey, formatStatus(newVal))
						);
						return 1;
					})
			);
	}

	private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, String commandName) {
		dispatcher.register(
			ClientCommands.literal(commandName)
				.executes(context -> {
					openGui(context.getSource());
					return 1;
				})
				.then(ClientCommands.literal("gui").executes(context -> { openGui(context.getSource()); return 1; }))
				.then(ClientCommands.literal("config").executes(context -> { openGui(context.getSource()); return 1; }))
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
					ClientCommands.literal("enable")
						.executes(context -> {
							CustomizableHealthConfig config = CustomizableHealthConfig.get();
							config.enabled = true;
							CustomizableHealthConfig.save();
							context.getSource().sendFeedback(
								Component.translatable("customizable-player-health-indicator.feedback.enabled", config.preset.getDisplayName())
									.withStyle(ChatFormatting.GREEN)
							);
							return 1;
						})
				)
				.then(
					ClientCommands.literal("disable")
						.executes(context -> {
							CustomizableHealthConfig config = CustomizableHealthConfig.get();
							config.enabled = false;
							CustomizableHealthConfig.save();
							context.getSource().sendFeedback(
								Component.translatable("customizable-player-health-indicator.feedback.disabled")
									.withStyle(ChatFormatting.RED)
							);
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
									String raw = StringArgumentType.getString(context, "preset");
									try {
										HealthPreset selected = HealthPreset.valueOf(raw.toUpperCase(Locale.ROOT));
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
											Component.translatable("customizable-player-health-indicator.command.invalid_preset", raw)
												.withStyle(ChatFormatting.RED)
										);
										return 0;
									}
								})
						)
				)
				.then(
					ClientCommands.literal("position")
						.then(
							ClientCommands.argument("position", StringArgumentType.word())
								.suggests((context, builder) -> {
									builder.suggest("above");
									builder.suggest("below");
									return builder.buildFuture();
								})
								.executes(context -> {
									String raw = StringArgumentType.getString(context, "position").toLowerCase(Locale.ROOT);
									IndicatorPosition selected;
									if ("above".equals(raw)) {
										selected = IndicatorPosition.ABOVE_NAME;
									} else if ("below".equals(raw)) {
										selected = IndicatorPosition.BELOW_NAME;
									} else {
										context.getSource().sendError(
											Component.translatable("customizable-player-health-indicator.command.invalid_position", raw)
												.withStyle(ChatFormatting.RED)
										);
										return 0;
									}
									CustomizableHealthConfig config = CustomizableHealthConfig.get();
									config.position = selected;
									CustomizableHealthConfig.save();
									context.getSource().sendFeedback(
										Component.translatable("customizable-player-health-indicator.command.position_changed", selected.getDisplayName())
											.withStyle(ChatFormatting.GREEN)
									);
									return 1;
								})
						)
				)
				.then(
					ClientCommands.literal("texture")
						.then(
							ClientCommands.argument("texture", StringArgumentType.word())
								.suggests((context, builder) -> {
									for (HeartTextureStyle s : HeartTextureStyle.values()) {
										builder.suggest(s.name().toLowerCase(Locale.ROOT));
									}
									return builder.buildFuture();
								})
								.executes(context -> {
									String raw = StringArgumentType.getString(context, "texture");
									try {
										HeartTextureStyle selected = HeartTextureStyle.valueOf(raw.toUpperCase(Locale.ROOT));
										CustomizableHealthConfig config = CustomizableHealthConfig.get();
										config.heartTexture = selected;
										CustomizableHealthConfig.save();
										context.getSource().sendFeedback(
											Component.translatable("customizable-player-health-indicator.command.texture_changed", selected.getDisplayName())
												.withStyle(ChatFormatting.GREEN)
										);
										return 1;
									} catch (IllegalArgumentException e) {
										context.getSource().sendError(
											Component.translatable("customizable-player-health-indicator.command.invalid_texture", raw)
												.withStyle(ChatFormatting.RED)
										);
										return 0;
									}
								})
						)
				)
				.then(
					ClientCommands.literal("distance")
						.then(
							ClientCommands.argument("meters", IntegerArgumentType.integer(8, 64))
								.executes(context -> {
									int dist = IntegerArgumentType.getInteger(context, "meters");
									CustomizableHealthConfig config = CustomizableHealthConfig.get();
									config.maxDistance = dist;
									CustomizableHealthConfig.save();
									context.getSource().sendFeedback(
										Component.translatable("customizable-player-health-indicator.command.distance_changed", dist)
											.withStyle(ChatFormatting.GREEN)
									);
									return 1;
								})
						)
				)
				.then(
					ClientCommands.literal("scale")
						.then(
							ClientCommands.argument("scale", FloatArgumentType.floatArg(0.5f, 2.0f))
								.executes(context -> {
									float scale = FloatArgumentType.getFloat(context, "scale");
									CustomizableHealthConfig config = CustomizableHealthConfig.get();
									config.indicatorScale = scale;
									CustomizableHealthConfig.save();
									context.getSource().sendFeedback(
										Component.translatable("customizable-player-health-indicator.command.scale_changed", String.format(Locale.ROOT, "%.2f", scale))
											.withStyle(ChatFormatting.GREEN)
									);
									return 1;
								})
						)
				)
				.then(
					ClientCommands.literal("barwidth")
						.then(
							ClientCommands.argument("segments", IntegerArgumentType.integer(6, 20))
								.executes(context -> {
									int width = IntegerArgumentType.getInteger(context, "segments");
									CustomizableHealthConfig config = CustomizableHealthConfig.get();
									config.barWidth = width;
									CustomizableHealthConfig.save();
									context.getSource().sendFeedback(
										Component.translatable("customizable-player-health-indicator.command.bar_width_changed", width)
											.withStyle(ChatFormatting.GREEN)
									);
									return 1;
								})
						)
				)
				.then(
					ClientCommands.literal("barheight")
						.then(
							ClientCommands.argument("height", FloatArgumentType.floatArg(0.5f, 2.0f))
								.executes(context -> {
									float height = FloatArgumentType.getFloat(context, "height");
									CustomizableHealthConfig config = CustomizableHealthConfig.get();
									config.barHeight = height;
									CustomizableHealthConfig.save();
									context.getSource().sendFeedback(
										Component.translatable("customizable-player-health-indicator.command.bar_height_changed", String.format(Locale.ROOT, "%.2f", height))
											.withStyle(ChatFormatting.GREEN)
									);
									return 1;
								})
						)
				)
				.then(createToggleSubcommand("percentage", "customizable-player-health-indicator.command.bar_percentage_status",
					config -> config.showBarPercentage = !config.showBarPercentage,
					(config, val) -> config.showBarPercentage = val,
					config -> config.showBarPercentage))
				.then(createToggleSubcommand("animations", "customizable-player-health-indicator.command.animations_status",
					config -> config.animationsEnabled = !config.animationsEnabled,
					(config, val) -> config.animationsEnabled = val,
					config -> config.animationsEnabled))
				.then(
					ClientCommands.literal("animspeed")
						.then(
							ClientCommands.argument("speed", FloatArgumentType.floatArg(1.0f, 20.0f))
								.executes(context -> {
									float speed = FloatArgumentType.getFloat(context, "speed");
									CustomizableHealthConfig config = CustomizableHealthConfig.get();
									config.animationSpeed = speed;
									CustomizableHealthConfig.save();
									context.getSource().sendFeedback(
										Component.translatable("customizable-player-health-indicator.command.animation_speed_changed", String.format(Locale.ROOT, "%.1f", speed))
											.withStyle(ChatFormatting.GREEN)
									);
									return 1;
								})
						)
				)
				.then(createToggleSubcommand("absorption", "customizable-player-health-indicator.command.absorption_status",
					config -> config.showAbsorption = !config.showAbsorption,
					(config, val) -> config.showAbsorption = val,
					config -> config.showAbsorption))
				.then(createToggleSubcommand("sneaking", "customizable-player-health-indicator.command.sneaking_status",
					config -> config.hideWhenSneaking = !config.hideWhenSneaking,
					(config, val) -> config.hideWhenSneaking = val,
					config -> config.hideWhenSneaking))
				.then(createToggleSubcommand("self", "customizable-player-health-indicator.command.self_status",
					config -> config.showSelf = !config.showSelf,
					(config, val) -> config.showSelf = val,
					config -> config.showSelf))
				.then(createToggleSubcommand("colorgrading", "customizable-player-health-indicator.command.color_grading_status",
					config -> config.colorGrading = !config.colorGrading,
					(config, val) -> config.colorGrading = val,
					config -> config.colorGrading))
				.then(createToggleSubcommand("scoreboard", "customizable-player-health-indicator.command.scoreboard_status",
					config -> config.scoreboardFallback = !config.scoreboardFallback,
					(config, val) -> config.scoreboardFallback = val,
					config -> config.scoreboardFallback))
				.then(
					ClientCommands.literal("status")
						.executes(context -> {
							sendStatus(context.getSource());
							return 1;
						})
				)
				.then(
					ClientCommands.literal("reset")
						.executes(context -> {
							CustomizableHealthConfig config = CustomizableHealthConfig.get();
							config.enabled = true;
							config.preset = HealthPreset.HEARTS;
							config.position = IndicatorPosition.ABOVE_NAME;
							config.heartTexture = HeartTextureStyle.VANILLA;
							config.showAbsorption = true;
							config.showSelf = false;
							config.hideWhenSneaking = true;
							config.maxDistance = 32.0f;
							config.indicatorScale = 1.0f;
							config.barWidth = 10;
							config.barHeight = 1.0f;
							config.showBarPercentage = false;
							config.animationsEnabled = true;
							config.animationSpeed = 10.0f;
							config.colorGrading = true;
							config.scoreboardFallback = true;
							CustomizableHealthConfig.save();

							context.getSource().sendFeedback(
								Component.translatable("customizable-player-health-indicator.command.reset_success")
									.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
							);
							return 1;
						})
				)
				.then(
					ClientCommands.literal("help")
						.executes(context -> {
							sendHelp(context.getSource(), commandName);
							return 1;
						})
				)
		);
	}

	private static void sendStatus(FabricClientCommandSource source) {
		CustomizableHealthConfig config = CustomizableHealthConfig.get();
		source.sendFeedback(Component.translatable("customizable-player-health-indicator.command.status_title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		source.sendFeedback(Component.literal(" - Status: ").withStyle(ChatFormatting.GRAY).append(formatStatus(config.enabled)));
		source.sendFeedback(Component.literal(" - Preset: ").withStyle(ChatFormatting.GRAY).append(config.preset.getDisplayName().copy().withStyle(ChatFormatting.YELLOW)));
		source.sendFeedback(Component.literal(" - Position: ").withStyle(ChatFormatting.GRAY).append(config.position.getDisplayName().copy().withStyle(ChatFormatting.YELLOW)));
		source.sendFeedback(Component.literal(" - Texture: ").withStyle(ChatFormatting.GRAY).append(config.heartTexture.getDisplayName().copy().withStyle(ChatFormatting.YELLOW)));
		source.sendFeedback(Component.literal(" - Distance: ").withStyle(ChatFormatting.GRAY).append(Component.literal(Math.round(config.maxDistance) + "m").withStyle(ChatFormatting.YELLOW)));
		source.sendFeedback(Component.literal(" - Scale: ").withStyle(ChatFormatting.GRAY).append(Component.literal(String.format(Locale.ROOT, "%.2fx", config.indicatorScale)).withStyle(ChatFormatting.YELLOW)));
		source.sendFeedback(Component.literal(" - Bar Size: ").withStyle(ChatFormatting.GRAY).append(Component.literal(config.barWidth + "x" + String.format(Locale.ROOT, "%.2f", config.barHeight)).withStyle(ChatFormatting.YELLOW)));
		source.sendFeedback(Component.literal(" - Bar Percentage: ").withStyle(ChatFormatting.GRAY).append(formatStatus(config.showBarPercentage)));
		source.sendFeedback(Component.literal(" - Animations: ").withStyle(ChatFormatting.GRAY).append(formatStatus(config.animationsEnabled)).append(Component.literal(" (" + Math.round(config.animationSpeed) + ")").withStyle(ChatFormatting.GRAY)));
		source.sendFeedback(Component.literal(" - Absorption: ").withStyle(ChatFormatting.GRAY).append(formatStatus(config.showAbsorption)));
		source.sendFeedback(Component.literal(" - Hide Sneaking: ").withStyle(ChatFormatting.GRAY).append(formatStatus(config.hideWhenSneaking)));
		source.sendFeedback(Component.literal(" - Show Self (F5): ").withStyle(ChatFormatting.GRAY).append(formatStatus(config.showSelf)));
		source.sendFeedback(Component.literal(" - Color Grading: ").withStyle(ChatFormatting.GRAY).append(formatStatus(config.colorGrading)));
		source.sendFeedback(Component.literal(" - Scoreboard Fallback: ").withStyle(ChatFormatting.GRAY).append(formatStatus(config.scoreboardFallback)));
	}

	private static void sendHelp(FabricClientCommandSource source, String commandName) {
		source.sendFeedback(Component.translatable("customizable-player-health-indicator.command.help_header").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		addHelpLine(source, "/" + commandName + " [gui|config]", "Open settings screen");
		addHelpLine(source, "/" + commandName + " toggle", "Quick toggle indicators ON / OFF");
		addHelpLine(source, "/" + commandName + " preset <name>", "Switch preset (hearts, compact, bar, numeric, lifesteal)");
		addHelpLine(source, "/" + commandName + " position <above|below>", "Set position above or below nametag");
		addHelpLine(source, "/" + commandName + " texture <vanilla|hardcore|unicode>", "Set heart texture style");
		addHelpLine(source, "/" + commandName + " distance <8-64>", "Set max render distance in blocks");
		addHelpLine(source, "/" + commandName + " scale <0.5-2.0>", "Set indicator scale");
		addHelpLine(source, "/" + commandName + " barwidth <6-20>", "Set health bar width in segments");
		addHelpLine(source, "/" + commandName + " barheight <0.5-2.0>", "Set health bar height scale");
		addHelpLine(source, "/" + commandName + " percentage [on|off]", "Toggle bar percentage display");
		addHelpLine(source, "/" + commandName + " animations [on|off]", "Toggle smooth health animations");
		addHelpLine(source, "/" + commandName + " animspeed <1-20>", "Set animation speed");
		addHelpLine(source, "/" + commandName + " absorption [on|off]", "Toggle golden apple absorption");
		addHelpLine(source, "/" + commandName + " sneaking [on|off]", "Toggle hide when sneaking");
		addHelpLine(source, "/" + commandName + " self [on|off]", "Toggle show self in third-person");
		addHelpLine(source, "/" + commandName + " colorgrading [on|off]", "Toggle health color grading");
		addHelpLine(source, "/" + commandName + " scoreboard [on|off]", "Toggle scoreboard fallback");
		addHelpLine(source, "/" + commandName + " status", "View active configuration breakdown");
		addHelpLine(source, "/" + commandName + " reset", "Reset all settings to default");
	}

	private static void addHelpLine(FabricClientCommandSource source, String usage, String description) {
		source.sendFeedback(
			Component.literal(usage).withStyle(ChatFormatting.YELLOW)
				.append(Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY))
				.append(Component.literal(description).withStyle(ChatFormatting.WHITE))
		);
	}
}
