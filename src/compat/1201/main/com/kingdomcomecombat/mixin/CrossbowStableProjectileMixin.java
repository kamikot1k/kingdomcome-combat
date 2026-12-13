package com.kingdomcomecombat.mixin;

import com.kingdomcomecombat.KingdomComeCombat;
import com.kingdomcomecombat.equipment.RangedWeaponAttributes;
import com.kingdomcomecombat.equipment.RangedWeaponAttributesRegistry;
import com.kingdomcomecombat.equipment.RangedWeaponUsage;
import com.kingdomcomecombat.projectile.StableProjectileAccess;
import com.kingdomcomecombat.passive.PassiveSkillPerks;
import com.kingdomcomecombat.compat.LegacyItemEnchantments;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public class CrossbowStableProjectileMixin {
    private static final Identifier STABLE_ENCHANTMENT_ID = new Identifier(KingdomComeCombat.MOD_ID, "stable");
    private static final Identifier POWERFUL_ENCHANTMENT_ID = new Identifier(KingdomComeCombat.MOD_ID, "powerful");

    @Inject(method = "getPullTime", at = @At("RETURN"), cancellable = true)
    private static void kingdomcomecombat$applyDrawSpeed(
            ItemStack stack,
            CallbackInfoReturnable<Integer> cir
    ) {
        double speed = RangedWeaponAttributesRegistry.get(stack).drawSpeed();
        cir.setReturnValue(Math.max(1, (int) Math.ceil(cir.getReturnValueI() / speed)));
    }

    @Inject(method = "usageTick", at = @At("HEAD"))
    private void kingdomcomecombat$consumeDrawStamina(
            World world,
            LivingEntity user,
            ItemStack stack,
            int remainingUseTicks,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci
    ) {
        if (!world.isClient()) {
            RangedWeaponUsage.consumeDrawStamina(user, stack);
        }
    }

    @Inject(method = "createArrow", at = @At("RETURN"))
    private static void kingdomcomecombat$markStableArrow(
            World world,
            LivingEntity shooter,
            ItemStack weaponStack,
            ItemStack projectileStack,
            CallbackInfoReturnable<PersistentProjectileEntity> cir
    ) {
        int level = kingdomcomecombat$enchantmentLevel(weaponStack, STABLE_ENCHANTMENT_ID);
        ProjectileEntity projectile = cir.getReturnValue();
        if (level <= 0 || !(projectile instanceof StableProjectileAccess stableProjectile)) {
            return;
        }

        stableProjectile.kingdomcomecombat$setStableLevel(level);
    }

    @WrapOperation(
            method = {"shoot", "m_40894_"},
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"),
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z", remap = false)
            }
    )
    private static boolean kingdomcomecombat$spawnCrossbowProjectile(
            World world, Entity projectile, Operation<Boolean> spawn,
            World shootingWorld, LivingEntity shooter, Hand hand, ItemStack weapon,
            ItemStack ammunition, float soundPitch, boolean creative, float speed, float divergence, float yaw
    ) {
        kingdomcomecombat$increasePowerfulProjectileSpeed(shooter, projectile, weapon, yaw);
        return spawn.call(world, projectile);
    }

    private static void kingdomcomecombat$increasePowerfulProjectileSpeed(
            LivingEntity shooter, Entity projectile, ItemStack weapon, float yaw
    ) {
        if (!(projectile instanceof PersistentProjectileEntity)) {
            RangedWeaponAttributes attributes = RangedWeaponAttributesRegistry.get(shooter.getActiveItem());
            projectile.setVelocity(projectile.getVelocity().multiply(attributes.projectileSpeed()));
            return;
        }

        RangedWeaponAttributes attributes = RangedWeaponAttributesRegistry.get(weapon);
        projectile.setVelocity(projectile.getVelocity().multiply(attributes.projectileSpeed()));

        double spreadMultiplier = PassiveSkillPerks.projectileSpreadMultiplier(shooter, weapon);
        double speedMultiplier = PassiveSkillPerks.projectileSpeedMultiplier(shooter, weapon);
        Vec3d velocity = projectile.getVelocity();
        if (velocity.lengthSquared() > 0.000001) {
            Vec3d intended = shooter.getRotationVec(1.0F).rotateY((float) Math.toRadians(-yaw));
            Vec3d corrected = intended.add(velocity.normalize().subtract(intended).multiply(spreadMultiplier));
            if (corrected.lengthSquared() > 0.000001) {
                projectile.setVelocity(corrected.normalize().multiply(velocity.length() * speedMultiplier));
            }
        }

        int level = kingdomcomecombat$enchantmentLevel(
                weapon,
                POWERFUL_ENCHANTMENT_ID
        );
        if (level <= 0) {
            return;
        }

        projectile.setVelocity(projectile.getVelocity().multiply(1.0 + level * 0.12));
    }

    private static int kingdomcomecombat$enchantmentLevel(ItemStack stack, Identifier enchantmentId) {
        if (stack == null) {
            return 0;
        }

        LegacyItemEnchantments enchantments = LegacyItemEnchantments.from(stack);
        if (enchantments == null || enchantments.isEmpty()) {
            return 0;
        }

        int level = 0;
        for (var entry : enchantments.getEnchantmentEntries()) {
            if (entry.getKey().matchesId(enchantmentId)) {
                level = Math.max(level, entry.getIntValue());
            }
        }

        return level;
    }
}
