package com.kingdomcomecombat.client.particle;

import net.minecraft.client.particle.Particle;

final class ParticleSpriteGuard {
    private ParticleSpriteGuard() {
    }

    static void select(Particle particle, Runnable selectSprite) {
        try {
            selectSprite.run();
        } catch (NullPointerException | IndexOutOfBoundsException | IllegalArgumentException unavailable) {
            // A vanilla sprite set has no readiness check and may be empty or unbound.
            particle.markDead();
        }
    }
}
