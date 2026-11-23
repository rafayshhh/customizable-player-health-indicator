package io.github.rafayshhh.shhhplayerhealthindicators.client.health;

import io.github.rafayshhh.shhhplayerhealthindicators.client.config.ShhhHealthConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;

/**
 * Health resolution engine that extracts entity health and absorption,
 * with graceful scoreboard fallback support for public servers.
 */
public class HealthTracker {

	public static HealthInfo extract(Avatar entity) {
		if (entity == null) {
			return null;
		}

		Minecraft mc = Minecraft.getInstance();

		// Check if entity is the local client player in third-person view
		if (mc.player != null && entity.getId() == mc.player.getId()) {
			if (!ShhhHealthConfig.get().showSelf) {
				return null;
			}
			float health = mc.player.getHealth();
			float maxHealth = mc.player.getMaxHealth();
			float absorption = mc.player.getAbsorptionAmount();
			return HealthInfo.of(health, maxHealth, absorption);
		}

		float health = entity.getHealth();
		float maxHealth = entity.getMaxHealth();
		float absorption = entity.getAbsorptionAmount();

		// Fallback for public servers: check belowName / list health scoreboard
		if (ShhhHealthConfig.get().scoreboardFallback && mc.level != null) {
			Scoreboard scoreboard = mc.level.getScoreboard();
			Objective belowNameObj = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);
			if (belowNameObj != null) {
				ReadOnlyScoreInfo scoreInfo = scoreboard.getPlayerScoreInfo(entity, belowNameObj);
				if (scoreInfo != null) {
					int scoreVal = scoreInfo.value();
					if (scoreVal > 0) {
						// When server masks raw entity health or clamps it, use scoreboard score
						if (health <= 0.0f || health == 20.0f) {
							health = (float) scoreVal;
							if (health > maxHealth) {
								maxHealth = health;
							}
						}
					}
				}
			}
		}

		return HealthInfo.of(health, maxHealth, absorption);
	}
}
