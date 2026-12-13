package com.kingdomcomecombat.mixin;

import com.kingdomcomecombat.equipment.BowDrawSpeedState;
import com.kingdomcomecombat.equipment.RangedWeaponAttributesRegistry;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BowItem.class)
public class BowRapidFireMixin {

    @WrapOperation(
            method = {"onStoppedUsing", "m_5551_"},
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/item/BowItem;getPullProgress(I)F"),
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BowItem;m_40661_(I)F", remap = false)
            }
    )
    private float kingdomcomecombat$applyRapidFireDrawSpeed(
            int useTicks,
            Operation<Float> original,
            ItemStack stack,
            World world,
            LivingEntity user,
            int remainingUseTicks
    ) {
        return original.call(Math.round(
                useTicks * BowDrawSpeedState.getDrawSpeed(stack, user, world)
        ));
    }

    @WrapOperation(
            method = {"onStoppedUsing", "m_5551_"},
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"),
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z", remap = false)
            }
    )
    private boolean kingdomcomecombat$applyProjectileSpeed(
            World world, Entity projectile, Operation<Boolean> spawn,
            ItemStack weapon, World shootingWorld, LivingEntity shooter, int remainingUseTicks
    ) {
        double multiplier = RangedWeaponAttributesRegistry.get(weapon).projectileSpeed();
        var velocity = projectile.getVelocity().multiply(multiplier);
        projectile.setVelocity(velocity);
        return spawn.call(world, projectile);
    }

    @Inject(method = "onStoppedUsing", at = @At("RETURN"))
    private void kingdomcomecombat$grantRapidFireAfterShot(
            ItemStack stack,
            World world,
            LivingEntity user,
            int remainingUseTicks,
            CallbackInfo ci
    ) {
        int usedTicks = stack.getMaxUseTime() - remainingUseTicks;
        boolean clientShot = world.isClient()
                && BowItem.getPullProgress(Math.round(
                usedTicks * BowDrawSpeedState.getDrawSpeed(stack, user, world)
        )) > 0.1F;
        if (!clientShot) {
            return;
        }

        BowDrawSpeedState.grantAfterShot(stack, user, world);
    }
}
