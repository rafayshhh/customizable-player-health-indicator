package io.github.rafayshhh.customizableplayerhealthindicator.client.config;

import net.minecraft.network.chat.Component;

public enum HealthPreset {
	HEARTS("hearts"),
	COMPACT("compact"),
	BAR("bar"),
	NUMERIC("numeric"),
	LIFESTEAL("lifesteal");

	private final String key;

	HealthPreset(String key) {
		this.key = key;
	}

	public Component getDisplayName() {
		return Component.translatable("customizable-player-health-indicator.preset." + this.key);
	}

	public HealthPreset next() {
		HealthPreset[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
