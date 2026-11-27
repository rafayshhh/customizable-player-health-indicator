package io.github.rafayshhh.customizableplayerhealthindicator.client.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.rafayshhh.customizableplayerhealthindicator.client.gui.CustomizableHealthConfigScreen;

public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return CustomizableHealthConfigScreen::new;
	}
}
