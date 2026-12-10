package io.github.rafayshhh.customizableplayerhealthindicator;

import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HealthPreset;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthAnimator;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthComponentBuilder;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AdvancedFeaturesTest {

	@AfterEach
	void tearDown() {
		HealthAnimator.clearCache();
		HealthComponentBuilder.clearCache();
	}

	@Test
	void testHealthBarWidthAndPercentageAndAbsorption() {
		CustomizableHealthConfig config = new CustomizableHealthConfig();
		config.barWidth = 16;
		config.showBarPercentage = true;
		config.showAbsorption = true;

		HealthInfo info = HealthInfo.of(10.0f, 20.0f, 4.0f);
		List<net.minecraft.network.chat.Component> rows = HealthComponentBuilder.buildRows(info, HealthPreset.BAR, config);
		assertEquals(1, rows.size());
		String text = rows.get(0).getString();
		assertTrue(text.contains("10/20"), "Should contain numeric health");
		assertTrue(text.contains("(50%)"), "Should contain 50% percentage");
		assertTrue(text.contains("(+4"), "Should contain absorption");
	}

	@Test
	void testAnimatorDamageRegenerationRapidAndDisabled() {
		CustomizableHealthConfig config = new CustomizableHealthConfig();
		config.animationsEnabled = true;
		config.animationSpeed = 10.0f;
		UUID id = UUID.randomUUID();
		long t0 = 1_000_000_000L;

		// Initial sight snaps to actual
		HealthInfo start = HealthAnimator.animateAt(id, HealthInfo.of(20.0f, 20.0f, 0.0f), config, t0);
		assertEquals(20.0f, start.health(), 0.001f);

		// Damage to 10 HP after 50ms -> should be between 10 and 20
		HealthInfo midDamage = HealthAnimator.animateAt(id, HealthInfo.of(10.0f, 20.0f, 0.0f), config, t0 + 50_000_000L);
		assertTrue(midDamage.health() < 20.0f && midDamage.health() > 10.0f, "Damage should animate smoothly");

		// Rapid consecutive heal to 18 HP after another 50ms -> should move toward 18
		HealthInfo midHeal = HealthAnimator.animateAt(id, HealthInfo.of(18.0f, 20.0f, 4.0f), config, t0 + 100_000_000L);
		assertTrue(midHeal.health() > midDamage.health() && midHeal.health() <= 18.0f, "Regen should animate upward");
		assertTrue(midHeal.absorption() > 0.0f && midHeal.absorption() <= 4.0f, "Absorption should animate");

		// Disabled animations return exact actual immediately
		config.animationsEnabled = false;
		HealthInfo instant = HealthAnimator.animateAt(id, HealthInfo.of(4.0f, 20.0f, 0.0f), config, t0 + 120_000_000L);
		assertEquals(4.0f, instant.health(), 0.001f);

		// Evict and clearCache
		assertEquals(1, HealthAnimator.getCacheSize());
		HealthAnimator.evict(id);
		assertEquals(0, HealthAnimator.getCacheSize());
	}

	@Test
	void testAnimatorCacheRemainsBounded() {
		CustomizableHealthConfig config = new CustomizableHealthConfig();
		config.animationsEnabled = true;
		for (int i = 0; i < 510; i++) {
			HealthAnimator.animateAt(new UUID(0L, i + 1L), HealthInfo.of(20.0f, 20.0f, 0.0f), config, i);
		}
		assertTrue(HealthAnimator.getCacheSize() <= 500);
	}

	@Test
	void testBackwardCompatibleConfigAndValidation(@TempDir Path tempDir) throws Exception {
		Path configPath = tempDir.resolve("customizable-player-health-indicator.json");
		// Old config without new fields
		Files.writeString(configPath, "{\"enabled\":true,\"preset\":\"COMPACT\",\"maxDistance\":24.0}", StandardCharsets.UTF_8);

		CustomizableHealthConfig loaded = CustomizableHealthConfig.loadFrom(configPath, null);
		assertEquals(1.0f, loaded.indicatorScale);
		assertEquals(10, loaded.barWidth);
		assertEquals(1.0f, loaded.barHeight);
		assertFalse(loaded.showBarPercentage);
		assertTrue(loaded.animationsEnabled);
		assertEquals(10.0f, loaded.animationSpeed);

		// Out-of-range values get clamped
		Files.writeString(configPath, "{\"indicatorScale\":99.0,\"barWidth\":2,\"barHeight\":-1.0,\"animationSpeed\":100.0}", StandardCharsets.UTF_8);
		CustomizableHealthConfig clamped = CustomizableHealthConfig.loadFrom(configPath, null);
		assertEquals(2.0f, clamped.indicatorScale);
		assertEquals(6, clamped.barWidth);
		assertEquals(0.5f, clamped.barHeight);
		assertEquals(20.0f, clamped.animationSpeed);
	}
}
