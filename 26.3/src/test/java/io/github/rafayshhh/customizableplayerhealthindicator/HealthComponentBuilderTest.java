package io.github.rafayshhh.customizableplayerhealthindicator;

import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HealthPreset;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthComponentBuilder;
import io.github.rafayshhh.customizableplayerhealthindicator.client.health.HealthInfo;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HealthComponentBuilderTest {

	private CustomizableHealthConfig config;

	@BeforeEach
	void setUp() {
		HealthComponentBuilder.clearCache();
		config = new CustomizableHealthConfig();
		config.showAbsorption = true;
	}

	@Test
	void testStandardHealthProducesSingleRow() {
		HealthInfo info = HealthInfo.of(20.0f, 20.0f, 0.0f);
		List<Component> rows = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);

		assertEquals(1, rows.size(), "Standard 20 HP should produce exactly 1 row");
		String row0 = rows.get(0).getString();
		// Should contain 10 hearts
		assertEquals(10, row0.length(), "Row 0 should contain exactly 10 heart glyphs");
		assertFalse(row0.contains(HealthComponentBuilder.SPRITE_SPACER), "Full 10-heart row should not have spacers");
	}

	@Test
	void testAbsorptionHeartsProduceSecondRowStacked() {
		// 20 HP (10 red) + 4 absorption (2 golden hearts) -> matches reference screenshot
		HealthInfo info = HealthInfo.of(20.0f, 20.0f, 4.0f);
		List<Component> rows = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);

		assertEquals(2, rows.size(), "10 red + 2 golden hearts should produce exactly 2 rows");
		
		String row0 = rows.get(0).getString();
		assertEquals(10, row0.length(), "Row 0 should contain 10 red hearts");

		String row1 = rows.get(1).getString();
		assertEquals(10, row1.length(), "Row 1 should be padded to 10 characters for left alignment");
		assertTrue(row1.startsWith(HealthComponentBuilder.SPRITE_ABS_FULL + HealthComponentBuilder.SPRITE_ABS_FULL),
				"Row 1 should begin with 2 golden absorption hearts");
		assertTrue(row1.contains(HealthComponentBuilder.SPRITE_SPACER),
				"Row 1 should contain invisible spacers for remaining slots");
	}

	@Test
	void testHighHealthProducesMultipleRowsWithoutMultiplier() {
		// 40 HP (20 red hearts)
		HealthInfo info = HealthInfo.of(40.0f, 40.0f, 0.0f);
		List<Component> rows = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);

		assertEquals(2, rows.size(), "40 HP should produce 2 rows of 10 hearts");
		assertEquals(10, rows.get(0).getString().length());
		assertEquals(10, rows.get(1).getString().length());
		assertFalse(rows.get(0).getString().contains("x2"), "Should never contain 'x2' multiplier");
		assertFalse(rows.get(1).getString().contains("x2"), "Should never contain 'x2' multiplier");
	}

	@Test
	void testThreeRowsForFiftyHealth() {
		// 50 HP (25 red hearts) with 60 max HP (30 containers)
		HealthInfo info = HealthInfo.of(50.0f, 60.0f, 0.0f);
		List<Component> rows = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);

		assertEquals(3, rows.size(), "30 max containers should produce 3 rows of 10");
		assertEquals(10, rows.get(0).getString().length(), "Row 0 should have 10 hearts");
		assertEquals(10, rows.get(1).getString().length(), "Row 1 should have 10 hearts");
		assertEquals(10, rows.get(2).getString().length(), "Row 2 should have 10 hearts");
	}

	@Test
	void testUnlimitedHeartRowsForLargeHealthPools() {
		// 120 HP (60 red hearts) + 16 absorption (8 golden hearts) = 68 total hearts -> 7 rows
		HealthInfo info = HealthInfo.of(120.0f, 120.0f, 16.0f);
		List<Component> rows = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);

		assertEquals(7, rows.size(), "All 68 hearts should be rendered across 7 rows with no row cap");
		for (int i = 0; i < 6; i++) {
			assertEquals(10, rows.get(i).getString().length(), "Full row " + i + " should have 10 hearts");
		}
		assertEquals(10, rows.get(6).getString().length(), "Final partial row should be padded to 10 characters");
		assertTrue(rows.get(6).getString().startsWith(HealthComponentBuilder.SPRITE_ABS_FULL.repeat(8)),
				"Final row should start with 8 golden absorption hearts");
	}

	@Test
	void testOtherPresetsProduceSingleRow() {
		HealthInfo info = HealthInfo.of(34.0f, 40.0f, 4.0f);

		List<Component> compact = HealthComponentBuilder.buildRows(info, HealthPreset.COMPACT, config);
		assertEquals(1, compact.size(), "Compact preset should produce 1 row");

		List<Component> bar = HealthComponentBuilder.buildRows(info, HealthPreset.BAR, config);
		assertEquals(1, bar.size(), "Bar preset should produce 1 row");

		List<Component> numeric = HealthComponentBuilder.buildRows(info, HealthPreset.NUMERIC, config);
		assertEquals(1, numeric.size(), "Numeric preset should produce 1 row");

		List<Component> lifesteal = HealthComponentBuilder.buildRows(info, HealthPreset.LIFESTEAL, config);
		assertEquals(1, lifesteal.size(), "Lifesteal preset should produce 1 row");
	}

	@Test
	void testFullHalfAndEmptyContainers() {
		// 11.0 HP (5 full + 1 half) out of 20.0 max (4 empty containers)
		HealthInfo info = HealthInfo.of(11.0f, 20.0f, 0.0f);
		List<Component> rows = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);
		assertEquals(1, rows.size());
		String row = rows.get(0).getString();
		assertEquals(10, row.length());
		assertTrue(row.startsWith(
			HealthComponentBuilder.SPRITE_FULL.repeat(5)
				+ HealthComponentBuilder.SPRITE_HALF
				+ HealthComponentBuilder.SPRITE_CONTAINER.repeat(4)
		));
	}

	@Test
	void testZeroHealthShowsAllEmptyContainers() {
		HealthInfo info = HealthInfo.of(0.0f, 20.0f, 0.0f);
		assertEquals(0.0f, info.healthPercentage());
		List<Component> rows = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);
		assertEquals(1, rows.size());
		assertEquals(HealthComponentBuilder.SPRITE_CONTAINER.repeat(10), rows.get(0).getString());
	}

	@Test
	void testFractionalHealthShowsHalfHeartAndFormatsCleanly() {
		// 0.2 HP is still alive -> should render 1 half heart + 9 empty containers
		HealthInfo tiny = HealthInfo.of(0.2f, 20.0f, 0.0f);
		String row = HealthComponentBuilder.buildRows(tiny, HealthPreset.HEARTS, config).get(0).getString();
		assertTrue(row.startsWith(HealthComponentBuilder.SPRITE_HALF + HealthComponentBuilder.SPRITE_CONTAINER.repeat(9)));

		assertEquals("0", HealthComponentBuilder.formatNumber(Float.NaN));
		assertEquals("-0.3", HealthComponentBuilder.formatNumber(-0.3f));
		assertEquals("-1.2", HealthComponentBuilder.formatNumber(-1.2f));
		assertEquals("2147483648", HealthComponentBuilder.formatNumber(2_147_483_648.0f));
		assertEquals("19.5", HealthComponentBuilder.formatNumber(19.5f));
	}

	@Test
	void testPartialRedHealthWithAbsorptionKeepsEmptyContainersInBaseRow() {
		// 10 HP (5 red + 5 empty) + 4 absorption (2 golden)
		HealthInfo info = HealthInfo.of(10.0f, 20.0f, 4.0f);
		List<Component> rows = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);
		assertEquals(2, rows.size());
		assertEquals(
			HealthComponentBuilder.SPRITE_FULL.repeat(5) + HealthComponentBuilder.SPRITE_CONTAINER.repeat(5),
			rows.get(0).getString()
		);
		assertTrue(rows.get(1).getString().startsWith(HealthComponentBuilder.SPRITE_ABS_FULL.repeat(2)));
	}

	@Test
	void testFractionalHealthRoundsUpToVisibleHalfHearts() {
		HealthInfo tiny = HealthInfo.of(0.2f, 20.0f, 0.0f);
		String tinyRow = HealthComponentBuilder.buildRows(tiny, HealthPreset.HEARTS, config).get(0).getString();
		assertTrue(tinyRow.startsWith(HealthComponentBuilder.SPRITE_HALF), "Any positive sub-heart health should remain visible");

		HealthInfo absorption = HealthInfo.of(20.0f, 20.0f, 0.2f);
		String secondRow = HealthComponentBuilder.buildRows(absorption, HealthPreset.HEARTS, config).get(1).getString();
		assertTrue(secondRow.startsWith(HealthComponentBuilder.SPRITE_ABS_HALF), "Any positive sub-heart absorption should remain visible");
	}
	@Test
	void testComponentCacheHitsAndInvalidation() {
		HealthInfo info = HealthInfo.of(20.0f, 20.0f, 0.0f);
		List<Component> first = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);
		List<Component> second = HealthComponentBuilder.buildRows(info, HealthPreset.HEARTS, config);
		assertSame(first, second, "Identical inputs should return cached immutable List<Component>");

		// Changing health invalidates
		List<Component> damaged = HealthComponentBuilder.buildRows(HealthInfo.of(18.0f, 20.0f, 0.0f), HealthPreset.HEARTS, config);
		assertNotSame(first, damaged);

		// Changing preset invalidates
		List<Component> compact = HealthComponentBuilder.buildRows(info, HealthPreset.COMPACT, config);
		assertNotSame(first, compact);
	}
}
