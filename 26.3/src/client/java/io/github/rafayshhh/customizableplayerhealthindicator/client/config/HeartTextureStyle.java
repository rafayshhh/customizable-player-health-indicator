package io.github.rafayshhh.customizableplayerhealthindicator.client.config;

import net.minecraft.network.chat.Component;

public enum HeartTextureStyle {
	VANILLA("vanilla"),
	HARDCORE("hardcore"),
	UNICODE("unicode");

	private final String key;

	HeartTextureStyle(String key) {
		this.key = key;
	}

	public Component getDisplayName() {
		return Component.translatable("customizable-player-health-indicator.heart_texture." + this.key);
	}

	public HeartTextureStyle next() {
		HeartTextureStyle[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
