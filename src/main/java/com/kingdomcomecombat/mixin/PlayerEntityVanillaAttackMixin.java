package com.kingdomcomecombat.mixin;

import com.kingdomcomecombat.combat.CombatItemUtil;
import com.kingdomcomecombat.stamina.ServerStaminaState;
import com.kingdomcomecombat.config.CombatServerConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class PlayerEntityVanillaAttackMixin {
    private static final double VANILLA_ATTACK_STAMINA_COST = 5.0;

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void kingdomcomecombat$enforceVanillaAttackRule(Entity target, CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.hasVehicle()) {
            ci.cancel();
            return;
        }

        if (player instanceof ServerPlayerEntity serverPlayer) {
            if (!CombatItemUtil.shouldUseVanillaEntityAttack(player, target)) {
                ci.cancel();
                return;
            }
            if (!CombatServerConfig.attacksDoNotConsumeStamina()
                    && !ServerStaminaState.consume(serverPlayer, VANILLA_ATTACK_STAMINA_COST)) {
                ci.cancel();
            }
        }
    }
}
