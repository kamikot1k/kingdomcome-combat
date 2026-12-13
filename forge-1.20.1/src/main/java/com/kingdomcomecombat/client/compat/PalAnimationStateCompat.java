package com.kingdomcomecombat.client.compat;

import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;

/** In playerAnimator the render pass is thread-local, shared by all player layers. */
public final class PalAnimationStateCompat {
    private PalAnimationStateCompat() {
    }

    public static boolean isFirstPersonPass() {
        return FirstPersonMode.isFirstPersonPass();
    }

    public static FirstPersonMode mode(boolean specialFirstPerson) {
        return specialFirstPerson ? FirstPersonMode.THIRD_PERSON_MODEL : FirstPersonMode.DISABLED;
    }
}
