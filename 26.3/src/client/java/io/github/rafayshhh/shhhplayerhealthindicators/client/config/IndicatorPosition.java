package io.github.rafayshhh.shhhplayerhealthindicators.client.config;

import net.minecraft.network.chat.Component;

public enum IndicatorPosition {
	ABOVE_NAME("shhh-player-health-indicators.position.above"),
	BELOW_NAME("shhh-player-health-indicators.position.below");

	private final String translationKey;

	IndicatorPosition(String translationKey) {
		this.translationKey = translationKey;
	}

	public String getTranslationKey() {
		return translationKey;
	}

	public Component getDisplayName() {
		return Component.translatable(translationKey);
	}

	public IndicatorPosition next() {
		IndicatorPosition[] values = values();
		return values[(this.ordinal() + 1) % values.length];
	}
}
