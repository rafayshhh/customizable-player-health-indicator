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
 * Balanced 2-column responsive layout preventing screen overflow on all GUI scales.
 */
public class ShhhHealthConfigScreen extends Screen {
	private static final int BUTTON_WIDTH = 150;
	private static final int BUTTON_HEIGHT = 20;

	private final Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

	public ShhhHealthConfigScreen(Screen parent) {
		super(Component.translatable("shhh-player-health-indicators.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.layout.addTitleHeader(this.title, this.font);

		LinearLayout content = LinearLayout.horizontal().spacing(8);
		LinearLayout leftCol = LinearLayout.vertical().spacing(4);
		LinearLayout rightCol = LinearLayout.vertical().spacing(4);

		// --- Left Column (5 Options) ---

		// 1. Master Enable Toggle
		Button enableButton = Button.builder(
			getEnableMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.enabled = !config.enabled;
				ShhhHealthConfig.save();
				button.setMessage(getEnableMessage());
			}
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(enableButton);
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
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(presetButton);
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
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(positionButton);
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
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(textureButton);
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
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(absorptionButton);
		addRenderableWidget(absorptionButton);

		// --- Right Column (5 Options) ---

		// 6. Max Distance Slider (8 blocks to 64 blocks)
		double initialDist = (ShhhHealthConfig.get().maxDistance - 8.0) / (64.0 - 8.0);
		AbstractSliderButton distanceSlider = new AbstractSliderButton(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, CommonComponents.EMPTY, initialDist) {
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
		rightCol.addChild(distanceSlider);
		addRenderableWidget(distanceSlider);

		// 7. Hide While Sneaking
		Button sneakingButton = Button.builder(
			getSneakingMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.hideWhenSneaking = !config.hideWhenSneaking;
				ShhhHealthConfig.save();
				button.setMessage(getSneakingMessage());
			}
		).width(BUTTON_WIDTH).build();
		rightCol.addChild(sneakingButton);
		addRenderableWidget(sneakingButton);

		// 8. Show Self in Third Person (F5)
		Button showSelfButton = Button.builder(
			getShowSelfMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.showSelf = !config.showSelf;
				ShhhHealthConfig.save();
				button.setMessage(getShowSelfMessage());
			}
		).width(BUTTON_WIDTH).build();
		rightCol.addChild(showSelfButton);
		addRenderableWidget(showSelfButton);

		// 9. Dynamic Color Grading
		Button colorGradingButton = Button.builder(
			getColorGradingMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.colorGrading = !config.colorGrading;
				ShhhHealthConfig.save();
				button.setMessage(getColorGradingMessage());
			}
		).width(BUTTON_WIDTH).build();
		rightCol.addChild(colorGradingButton);
		addRenderableWidget(colorGradingButton);

		// 10. Scoreboard / Public Server Fallback
		Button scoreboardButton = Button.builder(
			getScoreboardMessage(),
			button -> {
				ShhhHealthConfig config = ShhhHealthConfig.get();
				config.scoreboardFallback = !config.scoreboardFallback;
				ShhhHealthConfig.save();
				button.setMessage(getScoreboardMessage());
			}
		).width(BUTTON_WIDTH).build();
		rightCol.addChild(scoreboardButton);
		addRenderableWidget(scoreboardButton);

		// Assemble columns into horizontal content
		content.addChild(leftCol);
		content.addChild(rightCol);
		this.layout.addToContents(content);

		// Footer: Standard 200px Done Button
		Button doneButton = Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build();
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
