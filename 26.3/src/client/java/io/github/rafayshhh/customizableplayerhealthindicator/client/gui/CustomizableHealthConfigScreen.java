package io.github.rafayshhh.customizableplayerhealthindicator.client.gui;

import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HealthPreset;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.HeartTextureStyle;
import io.github.rafayshhh.customizableplayerhealthindicator.client.config.IndicatorPosition;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * In-game configuration screen for Customizable Player Health Indicator.
 * Balanced 2-column responsive layout preventing screen overflow on all GUI scales.
 */
public class CustomizableHealthConfigScreen extends Screen {
	private static final int BUTTON_WIDTH = 150;
	private static final int BUTTON_HEIGHT = 20;

	private final Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

	public CustomizableHealthConfigScreen(Screen parent) {
		super(Component.translatable("customizable-player-health-indicator.config.title"));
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
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.enabled = !config.enabled;
				CustomizableHealthConfig.save();
				button.setMessage(getEnableMessage());
			}
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(enableButton);
		addRenderableWidget(enableButton);

		// 2. Preset Selector
		Button presetButton = Button.builder(
			getPresetMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.preset = config.preset.next();
				CustomizableHealthConfig.save();
				button.setMessage(getPresetMessage());
			}
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(presetButton);
		addRenderableWidget(presetButton);

		// 3. Position Selector (Above / Below Name Tag)
		Button positionButton = Button.builder(
			getPositionMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.position = config.position.next();
				CustomizableHealthConfig.save();
				button.setMessage(getPositionMessage());
			}
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(positionButton);
		addRenderableWidget(positionButton);

		// 4. Heart Texture Style Selector (Vanilla / Hardcore / Unicode)
		Button textureButton = Button.builder(
			getTextureMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.heartTexture = config.heartTexture.next();
				CustomizableHealthConfig.save();
				button.setMessage(getTextureMessage());
			}
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(textureButton);
		addRenderableWidget(textureButton);

		// 5. Golden Apple / Absorption Hearts Toggle
		Button absorptionButton = Button.builder(
			getAbsorptionMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.showAbsorption = !config.showAbsorption;
				CustomizableHealthConfig.save();
				button.setMessage(getAbsorptionMessage());
			}
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(absorptionButton);
		addRenderableWidget(absorptionButton);

		// 6. Indicator Scale Slider (0.50x to 2.00x)
		double initialScale = (CustomizableHealthConfig.get().indicatorScale - 0.5) / 1.5;
		AbstractSliderButton scaleSlider = new AbstractSliderButton(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, CommonComponents.EMPTY, initialScale) {
			@Override
			protected void updateMessage() {
				float s = CustomizableHealthConfig.get().indicatorScale;
				setMessage(Component.translatable("customizable-player-health-indicator.config.indicator_scale", String.format(java.util.Locale.ROOT, "%.2fx", s)));
			}

			@Override
			protected void applyValue() {
				float raw = 0.5f + (float) this.value * 1.5f;
				float snapped = Math.round(raw * 20.0f) / 20.0f;
				CustomizableHealthConfig.get().indicatorScale = Math.clamp(snapped, 0.5f, 2.0f);
				CustomizableHealthConfig.save();
				updateMessage();
			}
		};
		scaleSlider.setMessage(Component.translatable("customizable-player-health-indicator.config.indicator_scale", String.format(java.util.Locale.ROOT, "%.2fx", CustomizableHealthConfig.get().indicatorScale)));
		leftCol.addChild(scaleSlider);
		addRenderableWidget(scaleSlider);

		// 7. Bar Width Selector (6 to 20 segments)
		Button barWidthButton = Button.builder(
			getBarWidthMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.barWidth = config.barWidth >= 20 ? 6 : config.barWidth + 2;
				CustomizableHealthConfig.save();
				button.setMessage(getBarWidthMessage());
			}
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(barWidthButton);
		addRenderableWidget(barWidthButton);

		// 8. Bar Percentage Toggle
		Button barPercentageButton = Button.builder(
			getBarPercentageMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.showBarPercentage = !config.showBarPercentage;
				CustomizableHealthConfig.save();
				button.setMessage(getBarPercentageMessage());
			}
		).width(BUTTON_WIDTH).build();
		leftCol.addChild(barPercentageButton);
		addRenderableWidget(barPercentageButton);

		// --- Right Column ---

		// 6. Max Distance Slider (8 blocks to 64 blocks)
		double initialDist = (CustomizableHealthConfig.get().maxDistance - 8.0) / (64.0 - 8.0);
		AbstractSliderButton distanceSlider = new AbstractSliderButton(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, CommonComponents.EMPTY, initialDist) {
			@Override
			protected void updateMessage() {
				int dist = Math.round(CustomizableHealthConfig.get().maxDistance);
				setMessage(Component.translatable("customizable-player-health-indicator.config.distance", dist));
			}

			@Override
			protected void applyValue() {
				float dist = 8.0f + (float) this.value * (64.0f - 8.0f);
				CustomizableHealthConfig.get().maxDistance = Math.round(dist);
				CustomizableHealthConfig.save();
				updateMessage();
			}
		};
		distanceSlider.setMessage(Component.translatable("customizable-player-health-indicator.config.distance", Math.round(CustomizableHealthConfig.get().maxDistance)));
		rightCol.addChild(distanceSlider);
		addRenderableWidget(distanceSlider);

		// 7. Hide While Sneaking
		Button sneakingButton = Button.builder(
			getSneakingMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.hideWhenSneaking = !config.hideWhenSneaking;
				CustomizableHealthConfig.save();
				button.setMessage(getSneakingMessage());
			}
		).width(BUTTON_WIDTH).build();
		rightCol.addChild(sneakingButton);
		addRenderableWidget(sneakingButton);

		// 8. Show Self in Third Person (F5)
		Button showSelfButton = Button.builder(
			getShowSelfMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.showSelf = !config.showSelf;
				CustomizableHealthConfig.save();
				button.setMessage(getShowSelfMessage());
			}
		).width(BUTTON_WIDTH).build();
		rightCol.addChild(showSelfButton);
		addRenderableWidget(showSelfButton);

		// 9. Dynamic Color Grading
		Button colorGradingButton = Button.builder(
			getColorGradingMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.colorGrading = !config.colorGrading;
				CustomizableHealthConfig.save();
				button.setMessage(getColorGradingMessage());
			}
		).width(BUTTON_WIDTH).build();
		rightCol.addChild(colorGradingButton);
		addRenderableWidget(colorGradingButton);

		// 10. Scoreboard / Public Server Fallback
		Button scoreboardButton = Button.builder(
			getScoreboardMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.scoreboardFallback = !config.scoreboardFallback;
				CustomizableHealthConfig.save();
				button.setMessage(getScoreboardMessage());
			}
		).width(BUTTON_WIDTH).build();
		rightCol.addChild(scoreboardButton);
		addRenderableWidget(scoreboardButton);

		// 11. Bar Height Slider (0.50x to 2.00x)
		double initialBarHeight = (CustomizableHealthConfig.get().barHeight - 0.5) / 1.5;
		AbstractSliderButton barHeightSlider = new AbstractSliderButton(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, CommonComponents.EMPTY, initialBarHeight) {
			@Override
			protected void updateMessage() {
				float h = CustomizableHealthConfig.get().barHeight;
				setMessage(Component.translatable("customizable-player-health-indicator.config.bar_height", String.format(java.util.Locale.ROOT, "%.2fx", h)));
			}

			@Override
			protected void applyValue() {
				float raw = 0.5f + (float) this.value * 1.5f;
				float snapped = Math.round(raw * 20.0f) / 20.0f;
				CustomizableHealthConfig.get().barHeight = Math.clamp(snapped, 0.5f, 2.0f);
				CustomizableHealthConfig.save();
				updateMessage();
			}
		};
		barHeightSlider.setMessage(Component.translatable("customizable-player-health-indicator.config.bar_height", String.format(java.util.Locale.ROOT, "%.2fx", CustomizableHealthConfig.get().barHeight)));
		rightCol.addChild(barHeightSlider);
		addRenderableWidget(barHeightSlider);

		// 12. Smooth Animations Toggle
		Button animationsButton = Button.builder(
			getAnimationsMessage(),
			button -> {
				CustomizableHealthConfig config = CustomizableHealthConfig.get();
				config.animationsEnabled = !config.animationsEnabled;
				CustomizableHealthConfig.save();
				button.setMessage(getAnimationsMessage());
			}
		).width(BUTTON_WIDTH).build();
		rightCol.addChild(animationsButton);
		addRenderableWidget(animationsButton);

		// 13. Animation Speed Slider (1 to 20)
		double initialAnimSpeed = (CustomizableHealthConfig.get().animationSpeed - 1.0) / 19.0;
		AbstractSliderButton animSpeedSlider = new AbstractSliderButton(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, CommonComponents.EMPTY, initialAnimSpeed) {
			@Override
			protected void updateMessage() {
				int speed = Math.round(CustomizableHealthConfig.get().animationSpeed);
				setMessage(Component.translatable("customizable-player-health-indicator.config.animation_speed", speed));
			}

			@Override
			protected void applyValue() {
				float raw = 1.0f + (float) this.value * 19.0f;
				CustomizableHealthConfig.get().animationSpeed = Math.round(raw);
				CustomizableHealthConfig.save();
				updateMessage();
			}
		};
		animSpeedSlider.setMessage(Component.translatable("customizable-player-health-indicator.config.animation_speed", Math.round(CustomizableHealthConfig.get().animationSpeed)));
		rightCol.addChild(animSpeedSlider);
		addRenderableWidget(animSpeedSlider);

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
		CustomizableHealthConfig.save();
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(this.parent);
		}
	}

	private Component getEnableMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("customizable-player-health-indicator.config.enabled"),
			CustomizableHealthConfig.get().enabled
		);
	}

	private Component getPresetMessage() {
		return Component.translatable("customizable-player-health-indicator.config.preset")
			.append(": ")
			.append(CustomizableHealthConfig.get().preset.getDisplayName());
	}

	private Component getPositionMessage() {
		return Component.translatable("customizable-player-health-indicator.config.position")
			.append(": ")
			.append(CustomizableHealthConfig.get().position.getDisplayName());
	}

	private Component getTextureMessage() {
		return Component.translatable("customizable-player-health-indicator.config.heart_texture")
			.append(": ")
			.append(CustomizableHealthConfig.get().heartTexture.getDisplayName());
	}

	private Component getAbsorptionMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("customizable-player-health-indicator.config.show_absorption"),
			CustomizableHealthConfig.get().showAbsorption
		);
	}

	private Component getSneakingMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("customizable-player-health-indicator.config.hide_sneaking"),
			CustomizableHealthConfig.get().hideWhenSneaking
		);
	}

	private Component getShowSelfMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("customizable-player-health-indicator.config.show_self"),
			CustomizableHealthConfig.get().showSelf
		);
	}

	private Component getColorGradingMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("customizable-player-health-indicator.config.color_grading"),
			CustomizableHealthConfig.get().colorGrading
		);
	}

	private Component getScoreboardMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("customizable-player-health-indicator.config.scoreboard_fallback"),
			CustomizableHealthConfig.get().scoreboardFallback
		);
	}

	private Component getBarWidthMessage() {
		return Component.translatable(
			"customizable-player-health-indicator.config.bar_width",
			CustomizableHealthConfig.get().barWidth
		);
	}

	private Component getBarPercentageMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("customizable-player-health-indicator.config.bar_percentage"),
			CustomizableHealthConfig.get().showBarPercentage
		);
	}

	private Component getAnimationsMessage() {
		return CommonComponents.optionStatus(
			Component.translatable("customizable-player-health-indicator.config.animations_enabled"),
			CustomizableHealthConfig.get().animationsEnabled
		);
	}
}
