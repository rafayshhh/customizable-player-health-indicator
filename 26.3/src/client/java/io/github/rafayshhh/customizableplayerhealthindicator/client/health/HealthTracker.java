package io.github.rafayshhh.customizableplayerhealthindicator.client.health;

import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Health resolution engine that extracts entity health and absorption,
 * with adaptive Lifesteal max-health tracking and multi-slot scoreboard fallback.
 */
public class HealthTracker {
	// Adaptive cache storing highest observed health to maintain accurate maxHealth during combat on Lifesteal servers
	private static final Map<UUID, Float> MAX_HEALTH_CACHE = new ConcurrentHashMap<>();
	private static final String[] COMMON_LIFESTEAL_OBJECTIVES = {
		"health", "hp", "hearts", "lifesteal", "life", "lifesteal_health"
	};

	// Throttled objective cache to eliminate per-frame scoreboard scanning overhead
	private static Objective cachedHealthObjective = null;
	private static long lastObjectiveScanTime = 0L;
	private static Scoreboard lastScoreboard = null;

	public static HealthInfo extract(Avatar entity) {
		if (entity == null) {
			return null;
		}

		Minecraft mc = Minecraft.getInstance();

		// Check if entity is the local client player in third-person view
		if (mc.player != null && entity.getId() == mc.player.getId()) {
			if (!CustomizableHealthConfig.get().showSelf) {
				return null;
			}
			UUID selfUuid = mc.player.getUUID();
			if (mc.player.isDeadOrDying()) {
				MAX_HEALTH_CACHE.remove(selfUuid);
			}
			float health = mc.player.getHealth();
			float maxHealth = mc.player.getMaxHealth();
			float absorption = mc.player.getAbsorptionAmount();

			float effectiveMax = updateMaxHealth(selfUuid, health, maxHealth);
			return HealthInfo.of(health, effectiveMax, absorption);
		}

		UUID uuid = entity.getUUID();
		boolean dying = entity.isDeadOrDying();
		if (dying) {
			MAX_HEALTH_CACHE.remove(uuid);
		}

		float health = entity.getHealth();
		float maxHealth = entity.getMaxHealth();
		float absorption = entity.getAbsorptionAmount();

		// Fallback for public/Lifesteal servers: check belowName, tab list, or custom objectives
		if (!dying && CustomizableHealthConfig.get().scoreboardFallback && mc.level != null) {
			Float scoreboardHealth = getScoreboardHealth(mc.level.getScoreboard(), entity);
			if (scoreboardHealth != null && Float.isFinite(scoreboardHealth) && scoreboardHealth > 0.0f) {
				// Use scoreboard health if raw entity health is masked, default 20.0f, or higher
				if (health <= 0.0f || health == 20.0f || scoreboardHealth > health) {
					health = scoreboardHealth;
				}
			}
		}

		float effectiveMax = updateMaxHealth(uuid, health, maxHealth);
		return HealthInfo.of(health, effectiveMax, absorption);
	}

	public static float updateMaxHealth(UUID uuid, float health, float maxHealth) {
		float safeHealth = Float.isFinite(health) ? Math.max(0.0f, health) : 0.0f;
		float safeMax = Float.isFinite(maxHealth) ? Math.max(1.0f, maxHealth) : 1.0f;
		float observedHighest = Math.max(safeMax, safeHealth);
		if (uuid == null) {
			return observedHighest;
		}
		if (MAX_HEALTH_CACHE.size() > 500) {
			MAX_HEALTH_CACHE.clear();
		}
		Float cached = MAX_HEALTH_CACHE.compute(uuid, (k, prev) -> prev == null ? observedHighest : Math.max(prev, observedHighest));
		return Math.max(safeMax, cached != null ? cached : observedHighest);
	}

	public static void evict(UUID uuid) {
		if (uuid != null) {
			MAX_HEALTH_CACHE.remove(uuid);
		}
	}

	public static void clearScoreboardCache() {
		cachedHealthObjective = null;
		lastScoreboard = null;
		lastObjectiveScanTime = 0L;
	}

	public static void clearCache() {
		MAX_HEALTH_CACHE.clear();
		clearScoreboardCache();
	}

	public static int getCacheSize() {
		return MAX_HEALTH_CACHE.size();
	}

	private static Float getScoreboardHealth(Scoreboard scoreboard, Avatar entity) {
		if (scoreboard == null || entity == null) {
			return null;
		}

		Objective obj = resolveHealthObjective(scoreboard);
		if (obj == null) {
			return null;
		}

		// Read score using entity, falling back to name-only ScoreHolder
		ReadOnlyScoreInfo scoreInfo = scoreboard.getPlayerScoreInfo(entity, obj);
		if (scoreInfo == null) {
			String name = entity.getScoreboardName();
			if (name != null && !name.isEmpty()) {
				scoreInfo = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly(name), obj);
			}
		}

		if (scoreInfo != null && scoreInfo.value() > 0) {
			return (float) scoreInfo.value();
		}

		return null;
	}

	/**
	 * Throttles scoreboard search to at most once per 1000ms (1 second) or when scoreboard changes.
	 * Eliminates redundant objective scanning loops on every frame for every visible entity.
	 */
	private static Objective resolveHealthObjective(Scoreboard scoreboard) {
		long now = System.currentTimeMillis();
		if (scoreboard != lastScoreboard || now - lastObjectiveScanTime > 1000L) {
			lastScoreboard = scoreboard;
			lastObjectiveScanTime = now;
			cachedHealthObjective = findHealthObjective(scoreboard);
		}
		return cachedHealthObjective;
	}

	private static Objective findHealthObjective(Scoreboard scoreboard) {
		// 1. Check DisplaySlot.BELOW_NAME
		Objective obj = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);

		// 2. Fallback to DisplaySlot.LIST (player list/tab health)
		if (obj == null) {
			obj = scoreboard.getDisplayObjective(DisplaySlot.LIST);
		}

		// 3. Fallback to objective with ObjectiveCriteria.HEALTH
		if (obj == null) {
			for (Objective candidate : scoreboard.getObjectives()) {
				if (candidate.getCriteria() == ObjectiveCriteria.HEALTH) {
					obj = candidate;
					break;
				}
			}
		}

		// 4. Fallback to common Lifesteal objective names
		if (obj == null) {
			for (String name : COMMON_LIFESTEAL_OBJECTIVES) {
				obj = scoreboard.getObjective(name);
				if (obj != null) {
					break;
				}
			}
		}

		return obj;
	}
}
