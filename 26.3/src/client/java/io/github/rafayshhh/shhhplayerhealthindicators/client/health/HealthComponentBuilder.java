package io.github.rafayshhh.shhhplayerhealthindicators.client.health;

import io.github.rafayshhh.shhhplayerhealthindicators.client.config.HealthPreset;
import io.github.rafayshhh.shhhplayerhealthindicators.client.config.ShhhHealthConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.Locale;

/**
 * Formats HealthInfo into rich, styled Component instances based on active preset.
 * Upgraded with RPG Tiered Hearts and Lifesteal SMP high-capacity health display.
 */
public class HealthComponentBuilder {
	// Status & Health Colors
	public static final TextColor COLOR_HIGH = TextColor.fromRgb(0x44FF66);        // Vibrant Emerald Green
	public static final TextColor COLOR_MED = TextColor.fromRgb(0xFFFF44);         // Bright Yellow
	public static final TextColor COLOR_LOW = TextColor.fromRgb(0xFFAA00);         // Amber Orange
	public static final TextColor COLOR_CRIT = TextColor.fromRgb(0xFF3333);        // Crimson Red
	public static final TextColor COLOR_ABSORPTION = TextColor.fromRgb(0xFFD700);  // Golden Apple Gold

	// Structural Colors
	public static final TextColor COLOR_HEART_FULL = TextColor.fromRgb(0xFF3838);  // Vibrant Red Heart
	public static final TextColor COLOR_HEART_HALF = TextColor.fromRgb(0xFF7B7B);  // Coral Half Heart
	public static final TextColor COLOR_EMPTY = TextColor.fromRgb(0x2E2E2E);       // Dark Container Charcoal
	public static final TextColor COLOR_DIVIDER = TextColor.fromRgb(0x666666);     // Dark Slate Separator
	public static final TextColor COLOR_MAX_HP = TextColor.fromRgb(0xDDDDDD);      // Crisp Silver Max HP
	public static final TextColor COLOR_MUTED_TAG = TextColor.fromRgb(0x888888);   // Muted Gray Label

	// RPG Tier Colors for Lifesteal High Health (> 20 HP)
	public static final TextColor TIER_1 = TextColor.fromRgb(0xFF3838); // Crimson Red (1-20 HP)
	public static final TextColor TIER_2 = TextColor.fromRgb(0xFFAA00); // Radiant Gold (21-40 HP)
	public static final TextColor TIER_3 = TextColor.fromRgb(0x44FF44); // Emerald Lime (41-60 HP)
	public static final TextColor TIER_4 = TextColor.fromRgb(0x00FFFF); // Diamond Aqua (61-80 HP)
	public static final TextColor TIER_5 = TextColor.fromRgb(0xFF55FF); // Ender Magenta (81-100+ HP)

	public static Component build(HealthInfo info, HealthPreset preset, ShhhHealthConfig config) {
		if (info == null) {
			return Component.empty();
		}

		return switch (preset) {
			case HEARTS -> buildHearts(info, config);
			case COMPACT -> buildCompact(info, config);
			case BAR -> buildBar(info, config);
			case NUMERIC -> buildNumeric(info, config);
			case LIFESTEAL -> buildLifesteal(info, config);
		};
	}

	/**
	 * Preset 1: Classic Hearts
	 * Standard health (<= 12 hearts): Displays classic full, half, empty, and golden absorption hearts.
	 * High health (> 12 hearts, Lifesteal): Displays RPG Tiered Hearts with tier indicator (e.g. "x2 ❤❤❤❤❤❤❤❤❤❤ 34/40").
	 */
	private static Component buildHearts(HealthInfo info, ShhhHealthConfig config) {
		MutableComponent root = Component.empty();

		float health = info.health();
		float maxHealth = info.maxHealth();
		int fullHearts = (int) (health / 2.0f);
		boolean halfHeart = (health % 2.0f) >= 0.5f;
		int totalContainers = Math.max(10, (int) Math.ceil(maxHealth / 2.0f));

		// Standard range: <= 12 containers (<= 24 HP)
		if (totalContainers <= 12) {
			for (int i = 0; i < fullHearts && i < totalContainers; i++) {
				root.append(Component.literal("❤").withStyle(Style.EMPTY.withColor(COLOR_HEART_FULL)));
			}
			int rendered = fullHearts;
			if (halfHeart && rendered < totalContainers) {
				root.append(Component.literal("❤").withStyle(Style.EMPTY.withColor(COLOR_HEART_HALF)));
				rendered++;
			}
			for (int i = rendered; i < totalContainers; i++) {
				root.append(Component.literal("❤").withStyle(Style.EMPTY.withColor(COLOR_EMPTY)));
			}
			if (config.showAbsorption && info.hasAbsorption()) {
				int goldHearts = (int) Math.ceil(info.absorption() / 2.0f);
				root.append(Component.literal(" "));
				for (int i = 0; i < goldHearts; i++) {
					root.append(Component.literal("❤").withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
				}
			}
			return root;
		}

		// Lifesteal High Health (> 12 containers / > 24 HP): RPG Tiered Hearts
		int currentTier = Math.max(1, (int) Math.ceil(health / 20.0f));
		TextColor currentTierColor = getTierColor(currentTier);
		TextColor prevTierColor = currentTier > 1 ? getTierColor(currentTier - 1) : COLOR_EMPTY;

		// Tier multiplier prefix: e.g. "x2 "
		root.append(Component.literal("x" + currentTier + " ")
			.withStyle(Style.EMPTY.withColor(currentTierColor).withBold(true)));

		// 10 hearts representing the active tier
		float healthInTier = health - ((currentTier - 1) * 20.0f);
		int fullHeartsInTier = (int) (healthInTier / 2.0f);
		boolean halfHeartInTier = (healthInTier % 2.0f) >= 0.5f;

		int renderedInTier = 0;
		for (int i = 0; i < fullHeartsInTier && renderedInTier < 10; i++) {
			root.append(Component.literal("❤").withStyle(Style.EMPTY.withColor(currentTierColor)));
			renderedInTier++;
		}
		if (halfHeartInTier && renderedInTier < 10) {
			root.append(Component.literal("❤").withStyle(Style.EMPTY.withColor(COLOR_HEART_HALF)));
			renderedInTier++;
		}
		for (int i = renderedInTier; i < 10; i++) {
			root.append(Component.literal("❤").withStyle(Style.EMPTY.withColor(prevTierColor)));
		}

		// Compact numeric counter: " 34/40"
		root.append(Component.literal(" " + formatNumber(health)).withStyle(Style.EMPTY.withColor(currentTierColor)));
		root.append(Component.literal("/").withStyle(Style.EMPTY.withColor(COLOR_DIVIDER)));
		root.append(Component.literal(formatNumber(maxHealth)).withStyle(Style.EMPTY.withColor(COLOR_MAX_HP)));

		// Absorption Tag
		if (config.showAbsorption && info.hasAbsorption()) {
			root.append(Component.literal(" +" + formatNumber(info.absorption()) + " 💛")
				.withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
		}

		return root;
	}

	/**
	 * Preset 2: Compact
	 * Example: "❤ 34/40 HP (+4.0 💛)"
	 */
	private static Component buildCompact(HealthInfo info, ShhhHealthConfig config) {
		MutableComponent root = Component.empty();
		TextColor hpColor = getHealthColor(info.percentage(), config.colorGrading);

		root.append(Component.literal("❤ ").withStyle(Style.EMPTY.withColor(COLOR_HEART_FULL)));
		root.append(Component.literal(formatNumber(info.health())).withStyle(Style.EMPTY.withColor(hpColor).withBold(true)));
		root.append(Component.literal("/").withStyle(Style.EMPTY.withColor(COLOR_DIVIDER)));
		root.append(Component.literal(formatNumber(info.maxHealth())).withStyle(Style.EMPTY.withColor(COLOR_MAX_HP)));
		root.append(Component.literal(" HP").withStyle(Style.EMPTY.withColor(COLOR_MUTED_TAG)));

		if (config.showAbsorption && info.hasAbsorption()) {
			root.append(Component.literal(" (+" + formatNumber(info.absorption()) + " 💛)")
				.withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
		}

		return root;
	}

	/**
	 * Preset 3: Health Bar
	 * Solid segmented bar without blurry dithering.
	 * Example: "[██████████] 34/40 (+4.0 💛)"
	 */
	private static Component buildBar(HealthInfo info, ShhhHealthConfig config) {
		MutableComponent root = Component.empty();
		TextColor hpColor = getHealthColor(info.percentage(), config.colorGrading);

		root.append(Component.literal("[").withStyle(Style.EMPTY.withColor(COLOR_DIVIDER)));

		int totalSegments = 10;
		int filledSegments = Math.round(info.percentage() * totalSegments);

		for (int i = 0; i < totalSegments; i++) {
			if (i < filledSegments) {
				root.append(Component.literal("█").withStyle(Style.EMPTY.withColor(hpColor)));
			} else {
				root.append(Component.literal("█").withStyle(Style.EMPTY.withColor(COLOR_EMPTY)));
			}
		}

		if (config.showAbsorption && info.hasAbsorption()) {
			int absSegments = Math.clamp(Math.round((info.absorption() / 4.0f) * 2), 1, 4);
			for (int i = 0; i < absSegments; i++) {
				root.append(Component.literal("█").withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
			}
		}

		root.append(Component.literal("] ").withStyle(Style.EMPTY.withColor(COLOR_DIVIDER)));
		root.append(Component.literal(formatNumber(info.health())).withStyle(Style.EMPTY.withColor(hpColor).withBold(true)));
		root.append(Component.literal("/").withStyle(Style.EMPTY.withColor(COLOR_DIVIDER)));
		root.append(Component.literal(formatNumber(info.maxHealth())).withStyle(Style.EMPTY.withColor(COLOR_MAX_HP)));

		if (config.showAbsorption && info.hasAbsorption()) {
			root.append(Component.literal(" (+" + formatNumber(info.absorption()) + ")")
				.withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
		}

		return root;
	}

	/**
	 * Preset 4: Minimal Numeric
	 * Example: "❤ 34.0 / 40.0 HP (+4.0)"
	 */
	private static Component buildNumeric(HealthInfo info, ShhhHealthConfig config) {
		MutableComponent root = Component.empty();
		TextColor hpColor = getHealthColor(info.percentage(), config.colorGrading);

		root.append(Component.literal("❤ ").withStyle(Style.EMPTY.withColor(COLOR_HEART_FULL)));
		root.append(Component.literal(formatNumber(info.health())).withStyle(Style.EMPTY.withColor(hpColor).withBold(true)));
		root.append(Component.literal(" / ").withStyle(Style.EMPTY.withColor(COLOR_DIVIDER)));
		root.append(Component.literal(formatNumber(info.maxHealth()) + " HP").withStyle(Style.EMPTY.withColor(COLOR_MAX_HP)));

		if (config.showAbsorption && info.hasAbsorption()) {
			root.append(Component.literal(" (+" + formatNumber(info.absorption()) + ")")
				.withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
		}

		return root;
	}

	/**
	 * Preset 5: Lifesteal
	 * Dedicated dual heart + HP readout tailored for Lifesteal SMP servers.
	 * Example: "❤ 17/20 Hearts  34/40 HP (+4.0 💛)"
	 */
	private static Component buildLifesteal(HealthInfo info, ShhhHealthConfig config) {
		MutableComponent root = Component.empty();
		TextColor hpColor = getHealthColor(info.percentage(), config.colorGrading);

		float hearts = info.health() / 2.0f;
		float maxHearts = info.maxHealth() / 2.0f;

		root.append(Component.literal("❤ ").withStyle(Style.EMPTY.withColor(COLOR_HEART_FULL)));
		root.append(Component.literal(formatNumber(hearts)).withStyle(Style.EMPTY.withColor(hpColor).withBold(true)));
		root.append(Component.literal("/").withStyle(Style.EMPTY.withColor(COLOR_DIVIDER)));
		root.append(Component.literal(formatNumber(maxHearts)).withStyle(Style.EMPTY.withColor(COLOR_MAX_HP)));
		root.append(Component.literal(" Hearts").withStyle(Style.EMPTY.withColor(COLOR_MUTED_TAG)));

		root.append(Component.literal("  " + formatNumber(info.health())).withStyle(Style.EMPTY.withColor(hpColor)));
		root.append(Component.literal("/").withStyle(Style.EMPTY.withColor(COLOR_DIVIDER)));
		root.append(Component.literal(formatNumber(info.maxHealth()) + " HP").withStyle(Style.EMPTY.withColor(COLOR_MAX_HP)));

		if (config.showAbsorption && info.hasAbsorption()) {
			root.append(Component.literal(" (+" + formatNumber(info.absorption()) + " 💛)")
				.withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
		}

		return root;
	}

	public static TextColor getTierColor(int tier) {
		return switch (tier) {
			case 1 -> TIER_1;
			case 2 -> TIER_2;
			case 3 -> TIER_3;
			case 4 -> TIER_4;
			default -> TIER_5;
		};
	}

	public static TextColor getHealthColor(float percentage, boolean colorGrading) {
		if (!colorGrading) {
			return COLOR_HIGH;
		}
		if (percentage >= 0.70f) {
			return COLOR_HIGH;
		} else if (percentage >= 0.45f) {
			return COLOR_MED;
		} else if (percentage >= 0.20f) {
			return COLOR_LOW;
		} else {
			return COLOR_CRIT;
		}
	}

	public static String formatNumber(float val) {
		if (Math.abs(val - Math.round(val)) < 0.05f) {
			return String.valueOf(Math.round(val));
		}
		return String.format(Locale.ROOT, "%.1f", val);
	}
}
