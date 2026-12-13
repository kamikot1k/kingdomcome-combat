package com.kingdomcomecombat.client.passive;

import com.kingdomcomecombat.combat.BeowulfArmState;

import java.util.List;

public final class ClientPassiveSkillUnlockState {
    private ClientPassiveSkillUnlockState() {
    }

    public static void replace(
            List<String> skillIds,
            int syncedCombatExperience,
            int syncedKillReward,
            int syncedPerfectBlockReward,
            int syncedPerfectCounterReward,
            int syncedAttackReward,
            int syncedMasterCounterReward,
            int syncedComboReward,
            double syncedVanillaExperienceMultiplier
    ) {
        BeowulfArmState.setClientUnlocked(false);
    }
}
