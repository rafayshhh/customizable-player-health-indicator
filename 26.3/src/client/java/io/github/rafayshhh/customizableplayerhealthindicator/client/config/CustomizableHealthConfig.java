package io.github.rafayshhh.customizableplayerhealthindicator.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.github.rafayshhh.customizableplayerhealthindicator.CustomizablePlayerHealthIndicator;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Thread-safe configuration manager for Customizable Player Health Indicator.
 * Handles loading, dirty-check saving, sanitization, and automatic error recovery.
 */
public class CustomizableHealthConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Path resolveConfigDir() {
		try {
			if (FabricLoader.getInstance() != null) {
				Path dir = FabricLoader.getInstance().getConfigDir();
				if (dir != null) {
					return dir;
				}
			}
		} catch (Throwable ignored) {
		}
		return Path.of("config");
	}

	private static final Path CONFIG_PATH = resolveConfigDir().resolve("customizable-player-health-indicator.json");
	private static final Path LEGACY_CONFIG_PATH = resolveConfigDir().resolve("shhh-player-health-indicators.json");

	private static CustomizableHealthConfig instance;

	// Configurable settings
	public boolean enabled = true;
	public HealthPreset preset = HealthPreset.HEARTS;
	public IndicatorPosition position = IndicatorPosition.ABOVE_NAME;
	public HeartTextureStyle heartTexture = HeartTextureStyle.VANILLA;
	public boolean showAbsorption = true;
	public boolean showSelf = false;
	public boolean hideWhenSneaking = true;
	public float maxDistance = 32.0f;
	public float indicatorScale = 1.0f;
	public int barWidth = 10;
	public float barHeight = 1.0f;
	public boolean showBarPercentage = false;
	public boolean animationsEnabled = true;
	public float animationSpeed = 10.0f;
	public boolean colorGrading = true;
	public boolean scoreboardFallback = true;

	// State tracking for dirty-check saving
	private transient boolean lastSavedEnabled = true;
	private transient HealthPreset lastSavedPreset = HealthPreset.HEARTS;
	private transient IndicatorPosition lastSavedPosition = IndicatorPosition.ABOVE_NAME;
	private transient HeartTextureStyle lastSavedHeartTexture = HeartTextureStyle.VANILLA;
	private transient boolean lastSavedShowAbsorption = true;
	private transient boolean lastSavedShowSelf = false;
	private transient boolean lastSavedHideWhenSneaking = true;
	private transient float lastSavedMaxDistance = 32.0f;
	private transient float lastSavedIndicatorScale = 1.0f;
	private transient int lastSavedBarWidth = 10;
	private transient float lastSavedBarHeight = 1.0f;
	private transient boolean lastSavedShowBarPercentage = false;
	private transient boolean lastSavedAnimationsEnabled = true;
	private transient float lastSavedAnimationSpeed = 10.0f;
	private transient boolean lastSavedColorGrading = true;
	private transient boolean lastSavedScoreboardFallback = true;
	private transient boolean isInitialized = false;

	public static CustomizableHealthConfig get() {
		if (instance == null) {
			load();
		}
		return instance;
	}

	public static synchronized void load() {
		instance = loadFrom(CONFIG_PATH, LEGACY_CONFIG_PATH);
	}

	public static CustomizableHealthConfig loadFrom(Path configPath, Path legacyPath) {
		boolean needsRewrite = false;
		CustomizableHealthConfig loaded;

		Path pathToLoad = Files.exists(configPath) ? configPath : (legacyPath != null && Files.exists(legacyPath) ? legacyPath : null);

		if (pathToLoad != null) {
			try {
				long fileSize = Files.size(pathToLoad);
				if (fileSize == 0) {
					CustomizablePlayerHealthIndicator.LOGGER.warn("Config file is empty. Restoring defaults.");
					loaded = new CustomizableHealthConfig();
					needsRewrite = true;
				} else {
					try (Reader reader = Files.newBufferedReader(pathToLoad, StandardCharsets.UTF_8)) {
						loaded = GSON.fromJson(reader, CustomizableHealthConfig.class);
					}
					if (loaded == null) {
						CustomizablePlayerHealthIndicator.LOGGER.warn("Config file contained null JSON. Restoring defaults.");
						loaded = new CustomizableHealthConfig();
						needsRewrite = true;
					}
				}
			} catch (JsonParseException e) {
				CustomizablePlayerHealthIndicator.LOGGER.warn("Config file has invalid JSON syntax. Recovering with defaults: {}", e.getMessage());
				loaded = new CustomizableHealthConfig();
				needsRewrite = true;
			} catch (Exception e) {
				CustomizablePlayerHealthIndicator.LOGGER.error("Failed to read config file. Using defaults.", e);
				loaded = new CustomizableHealthConfig();
				needsRewrite = true;
			}
		} else {
			loaded = new CustomizableHealthConfig();
			needsRewrite = true;
		}

		if (sanitize(loaded)) {
			needsRewrite = true;
		}

		loaded.lastSavedEnabled = loaded.enabled;
		loaded.lastSavedPreset = loaded.preset;
		loaded.lastSavedPosition = loaded.position;
		loaded.lastSavedHeartTexture = loaded.heartTexture;
		loaded.lastSavedShowAbsorption = loaded.showAbsorption;
		loaded.lastSavedShowSelf = loaded.showSelf;
		loaded.lastSavedHideWhenSneaking = loaded.hideWhenSneaking;
		loaded.lastSavedMaxDistance = loaded.maxDistance;
		loaded.lastSavedIndicatorScale = loaded.indicatorScale;
		loaded.lastSavedBarWidth = loaded.barWidth;
		loaded.lastSavedBarHeight = loaded.barHeight;
		loaded.lastSavedShowBarPercentage = loaded.showBarPercentage;
		loaded.lastSavedAnimationsEnabled = loaded.animationsEnabled;
		loaded.lastSavedAnimationSpeed = loaded.animationSpeed;
		loaded.lastSavedColorGrading = loaded.colorGrading;
		loaded.lastSavedScoreboardFallback = loaded.scoreboardFallback;
		loaded.isInitialized = true;

		if (needsRewrite || (legacyPath != null && pathToLoad == legacyPath)) {
			forceSaveTo(loaded, configPath);
		}

		return loaded;
	}

	public static synchronized void save() {
		if (instance == null) {
			instance = new CustomizableHealthConfig();
		}

		sanitize(instance);

		if (instance.isInitialized
			&& instance.enabled == instance.lastSavedEnabled
			&& instance.preset == instance.lastSavedPreset
			&& instance.position == instance.lastSavedPosition
			&& instance.heartTexture == instance.lastSavedHeartTexture
			&& instance.showAbsorption == instance.lastSavedShowAbsorption
			&& instance.showSelf == instance.lastSavedShowSelf
			&& instance.hideWhenSneaking == instance.lastSavedHideWhenSneaking
			&& Math.abs(instance.maxDistance - instance.lastSavedMaxDistance) < 0.01f
			&& Math.abs(instance.indicatorScale - instance.lastSavedIndicatorScale) < 0.001f
			&& instance.barWidth == instance.lastSavedBarWidth
			&& Math.abs(instance.barHeight - instance.lastSavedBarHeight) < 0.001f
			&& instance.showBarPercentage == instance.lastSavedShowBarPercentage
			&& instance.animationsEnabled == instance.lastSavedAnimationsEnabled
			&& Math.abs(instance.animationSpeed - instance.lastSavedAnimationSpeed) < 0.01f
			&& instance.colorGrading == instance.lastSavedColorGrading
			&& instance.scoreboardFallback == instance.lastSavedScoreboardFallback) {
			return;
		}

		forceSave();
	}

	private static synchronized void forceSave() {
		forceSaveTo(instance, CONFIG_PATH);
	}

	public static synchronized void forceSaveTo(CustomizableHealthConfig target, Path configPath) {
		try {
			Path parent = configPath.getParent();
			if (parent != null && !Files.exists(parent)) {
				Files.createDirectories(parent);
			}

			try (Writer writer = Files.newBufferedWriter(configPath, StandardCharsets.UTF_8)) {
				GSON.toJson(target, writer);
			}

			target.lastSavedEnabled = target.enabled;
			target.lastSavedPreset = target.preset;
			target.lastSavedPosition = target.position;
			target.lastSavedHeartTexture = target.heartTexture;
			target.lastSavedShowAbsorption = target.showAbsorption;
			target.lastSavedShowSelf = target.showSelf;
			target.lastSavedHideWhenSneaking = target.hideWhenSneaking;
			target.lastSavedMaxDistance = target.maxDistance;
			target.lastSavedIndicatorScale = target.indicatorScale;
			target.lastSavedBarWidth = target.barWidth;
			target.lastSavedBarHeight = target.barHeight;
			target.lastSavedShowBarPercentage = target.showBarPercentage;
			target.lastSavedAnimationsEnabled = target.animationsEnabled;
			target.lastSavedAnimationSpeed = target.animationSpeed;
			target.lastSavedColorGrading = target.colorGrading;
			target.lastSavedScoreboardFallback = target.scoreboardFallback;
			target.isInitialized = true;
		} catch (Exception e) {
			CustomizablePlayerHealthIndicator.LOGGER.error("Failed to write config file.", e);
		}
	}

	private static boolean sanitize(CustomizableHealthConfig config) {
		boolean modified = false;
		if (config.preset == null) {
			config.preset = HealthPreset.HEARTS;
			modified = true;
		}
		if (config.position == null) {
			config.position = IndicatorPosition.ABOVE_NAME;
			modified = true;
		}
		if (config.heartTexture == null) {
			config.heartTexture = HeartTextureStyle.VANILLA;
			modified = true;
		}
		if (!Float.isFinite(config.maxDistance)) {
			config.maxDistance = 32.0f;
			modified = true;
		} else {
			float clamped = Math.clamp(config.maxDistance, 8.0f, 64.0f);
			if (clamped != config.maxDistance) {
				config.maxDistance = clamped;
				modified = true;
			}
		}
		if (!Float.isFinite(config.indicatorScale)) {
			config.indicatorScale = 1.0f;
			modified = true;
		} else {
			float clamped = Math.clamp(config.indicatorScale, 0.5f, 2.0f);
			if (clamped != config.indicatorScale) {
				config.indicatorScale = clamped;
				modified = true;
			}
		}
		int clampedWidth = Math.clamp(config.barWidth, 6, 20);
		if (clampedWidth != config.barWidth) {
			config.barWidth = clampedWidth;
			modified = true;
		}
		if (!Float.isFinite(config.barHeight)) {
			config.barHeight = 1.0f;
			modified = true;
		} else {
			float clamped = Math.clamp(config.barHeight, 0.5f, 2.0f);
			if (clamped != config.barHeight) {
				config.barHeight = clamped;
				modified = true;
			}
		}
		if (!Float.isFinite(config.animationSpeed)) {
			config.animationSpeed = 10.0f;
			modified = true;
		} else {
			float clamped = Math.clamp(config.animationSpeed, 1.0f, 20.0f);
			if (clamped != config.animationSpeed) {
				config.animationSpeed = clamped;
				modified = true;
			}
		}
		return modified;
	}
}
