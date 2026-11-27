package io.github.rafayshhh.customizableplayerhealthindicator;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomizablePlayerHealthIndicator {
	public static final String MOD_ID = "customizable-player-health-indicator";
	public static final String MOD_NAME = "Customizable Player Health Indicator";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
