package io.github.rafayshhh.shhhplayerhealthindicators.client.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.rafayshhh.shhhplayerhealthindicators.client.gui.ShhhHealthConfigScreen;

public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return ShhhHealthConfigScreen::new;
	}
}
