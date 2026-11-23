package io.github.rafayshhh.shhhplayerhealthindicators.client.config;

import net.minecraft.network.chat.Component;

public enum HealthPreset {
	HEARTS("shhh-player-health-indicators.preset.hearts"),
	COMPACT("shhh-player-health-indicators.preset.compact"),
	BAR("shhh-player-health-indicators.preset.bar"),
	NUMERIC("shhh-player-health-indicators.preset.numeric"),
	LIFESTEAL("shhh-player-health-indicators.preset.lifesteal");

	private final String translationKey;

	HealthPreset(String translationKey) {
		this.translationKey = translationKey;
	}

	public String getTranslationKey() {
		return translationKey;
	}

	public Component getDisplayName() {
		return Component.translatable(translationKey);
	}

	public HealthPreset next() {
		HealthPreset[] values = values();
		return values[(this.ordinal() + 1) % values.length];
	}
}
