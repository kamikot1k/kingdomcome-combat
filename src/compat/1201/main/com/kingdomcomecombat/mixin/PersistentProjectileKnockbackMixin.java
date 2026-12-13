package com.kingdomcomecombat.mixin;

import com.kingdomcomecombat.projectile.ProjectileImpactHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PersistentProjectileEntity.class)
public class PersistentProjectileKnockbackMixin {
    // The Forge refmap does not remap selectors on this WrapOperation.
    @WrapOperation(
            method = {"onEntityHit", "m_5790_"},
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;addVelocity(DDD)V"),
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;m_5997_(DDD)V", remap = false)
            },
            require = 0
    )
    private void kingdomcomecombat$cancelProjectileKnockbackWithoutImpact(
            LivingEntity target, double x, double y, double z, Operation<Void> addVelocity
    ) {
        PersistentProjectileEntity projectile = (PersistentProjectileEntity) (Object) this;
        if (projectile.getWorld() instanceof ServerWorld world
                && ProjectileImpactHandler.hasImpactKnockback(world, projectile, target)) {
            addVelocity.call(target, x, y, z);
        }
    }
}
