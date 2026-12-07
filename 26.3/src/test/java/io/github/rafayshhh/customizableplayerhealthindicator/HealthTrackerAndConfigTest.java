package io.github.rafayshhh.customizableplayerhealthindicator;

import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HealthPreset;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HeartTextureStyle;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.IndicatorPosition;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthInfo;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthTracker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class HealthTrackerAndConfigTest {

	@AfterEach
	void tearDown() {
		HealthTracker.clearCache();
	}

	@Test
	void testHealthInfoSanitizesNonFiniteAndNegativeValues() {
		HealthInfo nanInfo = HealthInfo.of(Float.NaN, Float.NaN, Float.NaN);
		assertEquals(0.0f, nanInfo.health());
		assertEquals(1.0f, nanInfo.maxHealth());
		assertEquals(0.0f, nanInfo.absorption());

		HealthInfo infInfo = HealthInfo.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, -5.0f);
		assertEquals(0.0f, infInfo.health());
		assertEquals(1.0f, infInfo.maxHealth());
		assertEquals(0.0f, infInfo.absorption());
	}

	@Test
	void testMaxHealthUpgradesAndCacheCleanup() {
		UUID playerA = UUID.randomUUID();
		UUID playerB = UUID.randomUUID();

		assertEquals(20.0f, HealthTracker.updateMaxHealth(playerA, 20.0f, 20.0f));
		assertEquals(40.0f, HealthTracker.updateMaxHealth(playerA, 40.0f, 20.0f));
		assertEquals(60.0f, HealthTracker.updateMaxHealth(playerA, 60.0f, 60.0f));
		// Damaged down to 24 HP should retain 60 max HP
		assertEquals(60.0f, HealthTracker.updateMaxHealth(playerA, 24.0f, 20.0f));

		HealthTracker.updateMaxHealth(playerB, 20.0f, 20.0f);
		assertEquals(2, HealthTracker.getCacheSize());

		HealthTracker.evict(playerA);
		assertEquals(1, HealthTracker.getCacheSize());

		HealthTracker.clearCache();
		assertEquals(0, HealthTracker.getCacheSize());
	}

	@Test
	void testConfigMigrationPreservesUserSettings(@TempDir Path tempDir) throws Exception {
		Path newConfig = tempDir.resolve("customizable-player-health-indicator.json");
		Path legacyConfig = tempDir.resolve("shhh-player-health-indicators.json");

		String legacyJson = """
			{
			  "enabled": false,
			  "preset": "LIFESTEAL",
			  "position": "BELOW_NAME",
			  "heartTexture": "HARDCORE",
			  "showAbsorption": false,
			  "showSelf": true,
			  "hideWhenSneaking": false,
			  "maxDistance": 48.0,
			  "colorGrading": false,
			  "scoreboardFallback": false
			}
			""";
		Files.writeString(legacyConfig, legacyJson, StandardCharsets.UTF_8);

		CustomizableHealthConfig loaded = CustomizableHealthConfig.loadFrom(newConfig, legacyConfig);
		assertFalse(loaded.enabled);
		assertEquals(HealthPreset.LIFESTEAL, loaded.preset);
		assertEquals(IndicatorPosition.BELOW_NAME, loaded.position);
		assertEquals(HeartTextureStyle.HARDCORE, loaded.heartTexture);
		assertFalse(loaded.showAbsorption);
		assertTrue(loaded.showSelf);
		assertFalse(loaded.hideWhenSneaking);
		assertEquals(48.0f, loaded.maxDistance);
		assertFalse(loaded.colorGrading);
		assertFalse(loaded.scoreboardFallback);
		assertTrue(Files.exists(newConfig), "Migrated config should be written to new path");
	}

	@Test
	void testInvalidAndCorruptedConfigRecovery(@TempDir Path tempDir) throws Exception {
		Path configPath = tempDir.resolve("customizable-player-health-indicator.json");

		// 1. Corrupted JSON
		Files.writeString(configPath, "{ invalid json !!!", StandardCharsets.UTF_8);
		CustomizableHealthConfig recovered = CustomizableHealthConfig.loadFrom(configPath, null);
		assertTrue(recovered.enabled);
		assertEquals(HealthPreset.HEARTS, recovered.preset);
		assertEquals(32.0f, recovered.maxDistance);

		// 2. Empty file
		Files.writeString(configPath, "", StandardCharsets.UTF_8);
		CustomizableHealthConfig emptyRecovered = CustomizableHealthConfig.loadFrom(configPath, null);
		assertEquals(HealthPreset.HEARTS, emptyRecovered.preset);

		// 3. Invalid enum & out-of-range distance
		String invalidValuesJson = """
			{
			  "preset": "UNKNOWN_PRESET",
			  "position": null,
			  "heartTexture": "UNKNOWN_TEX",
			  "maxDistance": 999.0
			}
			""";
		Files.writeString(configPath, invalidValuesJson, StandardCharsets.UTF_8);
		CustomizableHealthConfig sanitized = CustomizableHealthConfig.loadFrom(configPath, null);
		assertEquals(HealthPreset.HEARTS, sanitized.preset);
		assertEquals(IndicatorPosition.ABOVE_NAME, sanitized.position);
		assertEquals(HeartTextureStyle.VANILLA, sanitized.heartTexture);
		assertEquals(64.0f, sanitized.maxDistance);
	}
}
