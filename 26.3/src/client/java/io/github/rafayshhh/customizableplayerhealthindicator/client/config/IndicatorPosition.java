package io.github.rafayshhh.customizableplayerhealthindicator.client.config;

import net.minecraft.network.chat.Component;

public enum IndicatorPosition {
	ABOVE_NAME("above"),
	BELOW_NAME("below");

	private final String key;

	IndicatorPosition(String key) {
		this.key = key;
	}

	public Component getDisplayName() {
		return Component.translatable("customizable-player-health-indicator.position." + this.key);
	}

	public IndicatorPosition next() {
		IndicatorPosition[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
