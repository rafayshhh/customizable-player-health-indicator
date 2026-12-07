package io.github.rafayshhh.customizableplayerhealthindicator.client.health;

public record HealthInfo(float health, float maxHealth, float absorption) {
	public static HealthInfo of(float health, float maxHealth, float absorption) {
		float safeHealth = Float.isFinite(health) ? Math.max(0.0f, health) : 0.0f;
		float finiteMax = Float.isFinite(maxHealth) ? maxHealth : 1.0f;
		float safeMax = Math.max(1.0f, Math.max(finiteMax, safeHealth));
		float safeAbsorption = Float.isFinite(absorption) ? Math.max(0.0f, absorption) : 0.0f;
		return new HealthInfo(safeHealth, safeMax, safeAbsorption);
	}

	public float totalHealth() {
		return this.health + this.absorption;
	}

	public float healthPercentage() {
		if (this.maxHealth <= 0.0f) {
			return 1.0f;
		}
		return Math.clamp(this.health / this.maxHealth, 0.0f, 1.0f);
	}

	public float percentage() {
		return healthPercentage();
	}

	public boolean hasAbsorption() {
		return this.absorption > 0.0f;
	}
}
