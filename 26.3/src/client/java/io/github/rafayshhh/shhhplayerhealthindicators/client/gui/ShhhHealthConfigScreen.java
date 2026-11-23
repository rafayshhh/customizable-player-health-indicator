package io.github.rafayshhh.shhhplayerhealthindicators.client.gui;

import io.github.rafayshhh.shhhplayerhealthindicators.client.config.HealthPreset;
import io.github.rafayshhh.shhhplayerhealthindicators.client.config.IndicatorPosition;
import io.github.rafayshhh.shhhplayerhealthindicators.client.config.ShhhHealthConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * In-game configuration screen for Shhh Player Health Indicators.
 * Accessible via Mod Menu or custom keybinds.
 */
public class ShhhHealthConfigScreen extends Screen {
	private final Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

	public ShhhHealthConfigScreen(Screen parent) {
		super(Component.translatable("shhh-player-health-indicators.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.layout.addTitleHeader(this.title, this.font);

		LinearLayout content = LinearLayout.vertical().spacing(4);

		// 1. Master Enable Toggle
		Button enableButton = Button.builder(
			getEnableMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.enabled = !config.enabled;
				ShhhHealthConfig.save();
				button.setMessage(getEnableMessage());
			}
		).width(210).build();
		content.addChild(enableButton);
		addRenderableWidget(enableButton);

		// 2. Preset Selector
		Button presetButton = Button.builder(
			getPresetMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.preset = config.preset.next();
				ShhhHealthConfig.save();
				button.setMessage(getPresetMessage());
			}
		).width(210).build();
		content.addChild(presetButton);
		addRenderableWidget(presetButton);

		// 3. Position Selector (Above / Below Name Tag)
		Button positionButton = Button.builder(
			getPositionMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.position = config.position.next();
				ShhhHealthConfig.save();
				button.setMessage(getPositionMessage());
			}
		).width(210).build();
		content.addChild(positionButton);
		addRenderableWidget(positionButton);

		// 4. Heart Texture Style Selector (Vanilla / Hardcore / Unicode)
		Button textureButton = Button.builder(
			getTextureMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.heartTexture = config.heartTexture.next();
				ShhhHealthConfig.save();
				button.setMessage(getTextureMessage());
			}
		).width(210).build();
		content.addChild(textureButton);
		addRenderableWidget(textureButton);

		// 5. Golden Apple / Absorption Hearts Toggle
		Button absorptionButton = Button.builder(
			getAbsorptionMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.showAbsorption = !config.showAbsorption;
				ShhhHealthConfig.save();
				button.setMessage(getAbsorptionMessage());
			}
		).width(210).build();
		content.addChild(absorptionButton);
		addRenderableWidget(absorptionButton);

		// 5. Hide While Sneaking
		Button sneakingButton = Button.builder(
			getSneakingMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.hideWhenSneaking = !config.hideWhenSneaking;
				ShhhHealthConfig.save();
				button.setMessage(getSneakingMessage());
			}
		).width(210).build();
		content.addChild(sneakingButton);
		addRenderableWidget(sneakingButton);

		// 6. Max Distance Slider (8 blocks to 64 blocks)
		double initialDist = (ShhhHealthConfig.get().maxDistance - 8.0) / (64.0 - 8.0);
		AbstractSliderButton distanceSlider = new AbstractSliderButton(0, 0, 210, 20, CommonComponents.EMPTY, initialDist) {
			@Override
			protected void updateMessage() {
				int dist = Math.round(ShhhHealthConfig.get().maxDistance);
				setMessage(Component.translatable("shhh-player-health-indicators.config.distance", dist));
			}

			@Override
			protected void applyValue() {
				float dist = 8.0f + (float) this.value * (64.0f - 8.0f);
				ShhhHealthConfig.get().maxDistance = Math.round(dist);
				ShhhHealthConfig.save();
				updateMessage();
			}
		};
		distanceSlider.setMessage(Component.translatable("shhh-player-health-indicators.config.distance", Math.round(ShhhHealthConfig.get().maxDistance)));
		content.addChild(distanceSlider);
		addRenderableWidget(distanceSlider);

		// 7. Show Self in Third Person (F5)
		Button showSelfButton = Button.builder(
			getShowSelfMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.showSelf = !config.showSelf;
				ShhhHealthConfig.save();
				button.setMessage(getShowSelfMessage());
			}
		).width(210).build();
		content.addChild(showSelfButton);
		addRenderableWidget(showSelfButton);

		// 8. Dynamic Color Grading
		Button colorGradingButton = Button.builder(
			getColorGradingMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.colorGrading = !config.colorGrading;
				ShhhHealthConfig.save();
				button.setMessage(getColorGradingMessage());
			}
		).width(210).build();
		content.addChild(colorGradingButton);
		addRenderableWidget(colorGradingButton);

		// 9. Scoreboard / Public Server Fallback
		Button scoreboardButton = Button.builder(
			getScoreboardMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.scoreboardFallback = !config.scoreboardFallback;
				ShhhHealthConfig.save();
				button.setMessage(getScoreboardMessage());
			}
		).width(210).build();
		content.addChild(scoreboardButton);
		addRenderableWidget(scoreboardButton);

		this.layout.addToContents(content);

		// 10. Done Button
		Button doneButton = Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(210).build();
		this.layout.addToFooter(doneButton);
		addRenderableWidget(doneButton);

		repositionElements();
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
	}

	@Override
	public void onClose() {
		ShhhHealthConfig.save();
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(this.parent);
		}
	}

	private Component getEnableMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("shhh-player-health-indicators.config.enabled"),
			ShhhHealthConfig.get().enabled
		);
	}

	private Component getPresetMessage() {
		return Component.translatable("shhh-player-health-indicators.config.preset")
			.append(": ")
			.append(ShhhHealthConfig.get().preset.getDisplayName());
	}

	private Component getPositionMessage() {
		return Component.translatable("shhh-player-health-indicators.config.position")
			.append(": ")
			.append(ShhhHealthConfig.get().position.getDisplayName());
	}

	private Component getTextureMessage() {
		return Component.translatable("shhh-player-health-indicators.config.heart_texture")
			.append(": ")
			.append(ShhhHealthConfig.get().heartTexture.getDisplayName());
	}

	private Component getAbsorptionMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("shhh-player-health-indicators.config.show_absorption"),
			ShhhHealthConfig.get().showAbsorption
		);
	}

	private Component getSneakingMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("shhh-player-health-indicators.config.hide_sneaking"),
			ShhhHealthConfig.get().hideWhenSneaking
		);
	}

	private Component getShowSelfMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("shhh-player-health-indicators.config.show_self"),
			ShhhHealthConfig.get().showSelf
		);
	}

	private Component getColorGradingMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("shhh-player-health-indicators.config.color_grading"),
			ShhhHealthConfig.get().colorGrading
		);
	}

	private Component getScoreboardMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("shhh-player-health-indicators.config.scoreboard_fallback"),
			ShhhHealthConfig.get().scoreboardFallback
		);
	}
}
