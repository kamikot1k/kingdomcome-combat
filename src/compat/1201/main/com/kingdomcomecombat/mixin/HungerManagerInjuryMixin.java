package com.kingdomcomecombat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.kingdomcomecombat.injury.InjuryTicker;
import com.kingdomcomecombat.injury.ModStatusEffects;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(HungerManager.class)
public class HungerManagerInjuryMixin {
    @WrapOperation(
            method = {"update", "m_38710_"},
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;canFoodHeal()Z"),
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;m_36325_()Z", remap = false)
            }
    )
    private boolean kingdomComeCombat$bleedingPreventsNaturalHealing(
            PlayerEntity player,
            Operation<Boolean> original
    ) {
        return !ModStatusEffects.hasBleeding(player) && original.call(player);
    }

    @WrapOperation(
            method = {"update", "m_38710_"},
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;heal(F)V"),
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;m_5634_(F)V", remap = false)
            }
    )
    private void kingdomComeCombat$creditNaturalHealing(
            PlayerEntity player,
            float amount,
            Operation<Void> original
    ) {
        float before = player.getHealth();
        original.call(player, amount);
        float healed = player.getHealth() - before;
        if (healed > 0.0F) {
            InjuryTicker.advanceNaturalRecoveryFromHeal(player, healed);
        }
    }

    @ModifyConstant(method = "update", constant = @Constant(intValue = 10))
    private int kingdomComeCombat$slowSaturationRegen(int original, PlayerEntity player) {
        return slowedNaturalRegenThreshold(original, player);
    }

    @ModifyConstant(method = "update", constant = @Constant(intValue = 80, ordinal = 0))
    private int kingdomComeCombat$slowFoodRegen(int original, PlayerEntity player) {
        return slowedNaturalRegenThreshold(original, player);
    }

    private static int slowedNaturalRegenThreshold(int original, PlayerEntity player) {
        return Math.max(1, (int) Math.ceil(original / InjuryTicker.naturalRegenerationMultiplier(player)));
    }
}
