package io.github.rafayshhh.customizableplayerhealthindicator.client.health;

import io.github.rafayshhh.customizableplayerhealthindicator.client.config.CustomizableHealthConfig;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Presentation-only health transition animator.
 * Smoothly interpolates displayed health and absorption toward actual HealthInfo
 * using frame-rate independent exponential decay.
 */
public class HealthAnimator {
	private static final int MAX_ENTRIES = 500;
	private static final float SNAP_THRESHOLD = 0.05f;
	private static final float MAX_DT_SECONDS = 0.1f;

	private static final class AnimatedState {
		float displayHealth;
		float displayAbsorption;
		float lastMaxHealth;
		long lastNanos;

		AnimatedState(float health, float absorption, float maxHealth, long nanos) {
			this.displayHealth = health;
			this.displayAbsorption = absorption;
			this.lastMaxHealth = maxHealth;
			this.lastNanos = nanos;
		}
	}

	private static final Map<UUID, AnimatedState> STATES = new ConcurrentHashMap<>();

	public static HealthInfo animate(UUID uuid, HealthInfo actual, CustomizableHealthConfig config) {
		return animateAt(uuid, actual, config, System.nanoTime());
	}

	public static HealthInfo animateAt(UUID uuid, HealthInfo actual, CustomizableHealthConfig config, long nowNanos) {
		if (actual == null || config == null || !config.animationsEnabled || uuid == null) {
			return actual;
		}

		float speed = Float.isFinite(config.animationSpeed) ? Math.clamp(config.animationSpeed, 1.0f, 20.0f) : 10.0f;

		AnimatedState state = STATES.get(uuid);
		if (state == null) {
			if (STATES.size() >= MAX_ENTRIES) {
				STATES.clear();
			}
			state = new AnimatedState(actual.health(), actual.absorption(), actual.maxHealth(), nowNanos);
			STATES.put(uuid, state);
			return actual;
		}

		float dt = Math.max(0.0f, Math.min(MAX_DT_SECONDS, (nowNanos - state.lastNanos) / 1_000_000_000.0f));
		state.lastNanos = nowNanos;

		if (Math.abs(state.lastMaxHealth - actual.maxHealth()) > 0.01f) {
			state.lastMaxHealth = actual.maxHealth();
			state.displayHealth = Math.min(state.displayHealth, actual.maxHealth());
		}

		float alpha = dt <= 0.0f ? 0.0f : (1.0f - (float) Math.exp(-speed * dt));
		state.displayHealth = stepToward(state.displayHealth, actual.health(), alpha);
		state.displayAbsorption = stepToward(state.displayAbsorption, actual.absorption(), alpha);

		return HealthInfo.of(state.displayHealth, actual.maxHealth(), state.displayAbsorption);
	}

	private static float stepToward(float current, float target, float alpha) {
		float diff = target - current;
		if (Math.abs(diff) <= SNAP_THRESHOLD) {
			return target;
		}
		float next = current + diff * alpha;
		if (Math.abs(target - next) <= SNAP_THRESHOLD) {
			return target;
		}
		return next;
	}

	public static void evict(UUID uuid) {
		if (uuid != null) {
			STATES.remove(uuid);
		}
	}

	public static void clearCache() {
		STATES.clear();
	}

	public static int getCacheSize() {
		return STATES.size();
	}
}
