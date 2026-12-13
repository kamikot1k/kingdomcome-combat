package com.kingdomcomecombat.client.animation;

import com.kingdomcomecombat.KingdomComeCombat;
import com.kingdomcomecombat.client.compat.PalAnimationStateCompat;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.api.layered.modifier.SpeedModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import net.minecraft.util.Identifier;

import java.util.function.BooleanSupplier;

final class CombatAnimationLayer extends ModifierLayer<KeyframeAnimationPlayer> {
    private static final Identifier NEUTRAL = new Identifier(KingdomComeCombat.MOD_ID, "neutral");
    private final BooleanSupplier specialFirstPerson;
    private final FirstPersonConfiguration configuration = new FirstPersonConfiguration(true, true, true, true);
    private SpeedModifier speedModifier;

    CombatAnimationLayer(BooleanSupplier specialFirstPerson) {
        this.specialFirstPerson = specialFirstPerson;
    }

    boolean play(Identifier id, int fadeTicks, float offsetSeconds) {
        KeyframeAnimationPlayer next = null;
        if (!NEUTRAL.equals(id)) {
            KeyframeAnimation clip = ClientPlayerAnimationOverrides.get(id);
            if (clip == null) {
                KingdomComeCombat.LOGGER.warn("Missing player animation {}", id);
                return false;
            }
            next = new KeyframeAnimationPlayer(clip, (int) (offsetSeconds * 20));
        }

        // Discard interrupted fades, keeping the speed modifier at the front.
        while (size() > (speedModifier == null ? 0 : 1)) {
            removeModifier(size() - 1);
        }
        if (fadeTicks > 0) {
            replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(fadeTicks, Ease.LINEAR), next, true);
        } else {
            setAnimation(next);
        }
        return true;
    }

    void setSpeed(float speed) {
        if (Math.abs(speed - 1.0F) < 0.001F) {
            if (speedModifier != null) {
                removeModifier(0);
                speedModifier = null;
            }
        } else if (speedModifier == null) {
            speedModifier = new SpeedModifier(speed);
            addModifierBefore(speedModifier);
        } else {
            speedModifier.speed = speed;
        }
    }

    @Override
    public boolean isActive() {
        // The stack only queries first-person mode on active layers, even at idle.
        return super.isActive() || specialFirstPerson.getAsBoolean();
    }

    @Override
    public FirstPersonMode getFirstPersonMode(float tickDelta) {
        return PalAnimationStateCompat.mode(specialFirstPerson.getAsBoolean());
    }

    @Override
    public FirstPersonConfiguration getFirstPersonConfiguration(float tickDelta) {
        return configuration;
    }
}
