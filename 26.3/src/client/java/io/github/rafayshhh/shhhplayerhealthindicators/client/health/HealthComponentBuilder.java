package io.github.rafayshhh.shhhplayerhealthindicators.client.health;

import io.github.rafayshhh.shhhplayerhealthindicators.client.config.HealthPreset;
import io.github.rafayshhh.shhhplayerhealthindicators.client.config.ShhhHealthConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.Locale;

/**
 * Formats HealthInfo into rich, styled Component instances based on active preset.
 */
public class HealthComponentBuilder {
	public static final TextColor COLOR_HIGH = TextColor.fromRgb(0x55FF55);     // Vibrant Green
	public static final TextColor COLOR_MED = TextColor.fromRgb(0xFFFF55);      // Yellow
	public static final TextColor COLOR_LOW = TextColor.fromRgb(0xFFAA00);      // Orange
	public static final TextColor COLOR_CRIT = TextColor.fromRgb(0xFF5555);     // Red
	public static final TextColor COLOR_ABSORPTION = TextColor.fromRgb(0xFFD700); // Golden Apple Gold
	public static final TextColor COLOR_EMPTY = TextColor.fromRgb(0x444444);    // Empty Heart Container

	public static Component build(HealthInfo info, HealthPreset preset, ShhhHealthConfig config) {
		if (info == null) {
			return Component.empty();
		}

		return switch (preset) {
			case HEARTS -> buildHearts(info, config);
			case COMPACT -> buildCompact(info, config);
			case BAR -> buildBar(info, config);
			case NUMERIC -> buildNumeric(info, config);
		};
	}

	/**
	 * Preset 1: Classic Hearts
	 * Renders vanilla-style hearts with red health, empty containers, and golden absorption hearts.
	 */
	private static Component buildHearts(HealthInfo info, ShhhHealthConfig config) {
		MutableComponent root = Component.empty();

		int fullHearts = (int) (info.health() / 2.0f);
		boolean halfHeart = (info.health() % 2.0f) >= 0.5f;
		int totalContainers = Math.max(10, (int) Math.ceil(info.maxHealth() / 2.0f));

		// If total containers exceeds 14, use a compressed format to avoid screen clutter
		if (totalContainers > 14) {
			TextColor hpColor = getHealthColor(info.percentage(), config.colorGrading);
			root.append(Component.literal("❤ ").withStyle(Style.EMPTY.withColor(hpColor)));
			root.append(Component.literal(formatNumber(info.health()) + "/" + formatNumber(info.maxHealth()))
				.withStyle(Style.EMPTY.withColor(hpColor)));

			if (config.showAbsorption && info.hasAbsorption()) {
				root.append(Component.literal(" + " + formatNumber(info.absorption()) + "❤")
					.withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
			}
			return root;
		}

		// 1. Red Full Hearts
		for (int i = 0; i < fullHearts && i < totalContainers; i++) {
			root.append(Component.literal("❤").withStyle(ChatFormatting.RED));
		}

		// 2. Red Half Heart
		int rendered = fullHearts;
		if (halfHeart && rendered < totalContainers) {
			root.append(Component.literal("❤").withStyle(ChatFormatting.DARK_RED));
			rendered++;
		}

		// 3. Empty Containers
		for (int i = rendered; i < totalContainers; i++) {
			root.append(Component.literal("❤").withStyle(Style.EMPTY.withColor(COLOR_EMPTY)));
		}

		// 4. Golden Apple / Enchanted Golden Apple Absorption Hearts
		if (config.showAbsorption && info.hasAbsorption()) {
			int goldHearts = (int) Math.ceil(info.absorption() / 2.0f);
			root.append(Component.literal(" "));
			for (int i = 0; i < goldHearts; i++) {
				root.append(Component.literal("❤").withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
			}
		}

		return root;
	}

	/**
	 * Preset 2: Compact
	 * Example: "❤ 20/20 +4.0 💛"
	 */
	private static Component buildCompact(HealthInfo info, ShhhHealthConfig config) {
		MutableComponent root = Component.empty();
		TextColor hpColor = getHealthColor(info.percentage(), config.colorGrading);

		root.append(Component.literal("❤ ").withStyle(Style.EMPTY.withColor(hpColor)));
		root.append(Component.literal(formatNumber(info.health()) + "/" + formatNumber(info.maxHealth()))
			.withStyle(Style.EMPTY.withColor(hpColor)));

		if (config.showAbsorption && info.hasAbsorption()) {
			root.append(Component.literal(" +" + formatNumber(info.absorption()) + " 💛")
				.withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
		}

		return root;
	}

	/**
	 * Preset 3: Health Bar
	 * Example: "[████████░░] 16.0 (+4.0)"
	 */
	private static Component buildBar(HealthInfo info, ShhhHealthConfig config) {
		MutableComponent root = Component.empty();
		TextColor hpColor = getHealthColor(info.percentage(), config.colorGrading);

		root.append(Component.literal("[").withStyle(ChatFormatting.GRAY));

		int totalSegments = 10;
		int filledSegments = Math.round(info.percentage() * totalSegments);

		for (int i = 0; i < totalSegments; i++) {
			if (i < filledSegments) {
				root.append(Component.literal("█").withStyle(Style.EMPTY.withColor(hpColor)));
			} else {
				root.append(Component.literal("░").withStyle(Style.EMPTY.withColor(COLOR_EMPTY)));
			}
		}

		if (config.showAbsorption && info.hasAbsorption()) {
			int absSegments = Math.clamp(Math.round((info.absorption() / 4.0f) * 2), 1, 6);
			for (int i = 0; i < absSegments; i++) {
				root.append(Component.literal("█").withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
			}
		}

		root.append(Component.literal("] ").withStyle(ChatFormatting.GRAY));
		root.append(Component.literal(formatNumber(info.health())).withStyle(Style.EMPTY.withColor(hpColor)));

		if (config.showAbsorption && info.hasAbsorption()) {
			root.append(Component.literal(" (+" + formatNumber(info.absorption()) + ")")
				.withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
		}

		return root;
	}

	/**
	 * Preset 4: Minimal Numeric
	 * Example: "20.0 HP (+4.0)"
	 */
	private static Component buildNumeric(HealthInfo info, ShhhHealthConfig config) {
		MutableComponent root = Component.empty();
		TextColor hpColor = getHealthColor(info.percentage(), config.colorGrading);

		root.append(Component.literal(formatNumber(info.health()) + " HP")
			.withStyle(Style.EMPTY.withColor(hpColor)));

		if (config.showAbsorption && info.hasAbsorption()) {
			root.append(Component.literal(" (+" + formatNumber(info.absorption()) + ")")
				.withStyle(Style.EMPTY.withColor(COLOR_ABSORPTION)));
		}

		return root;
	}

	public static TextColor getHealthColor(float percentage, boolean colorGrading) {
		if (!colorGrading) {
			return COLOR_HIGH;
		}
		if (percentage >= 0.6f) {
			return COLOR_HIGH;
		} else if (percentage >= 0.35f) {
			return COLOR_MED;
		} else if (percentage >= 0.15f) {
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
