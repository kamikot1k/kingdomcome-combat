package com.kingdomcomecombat.mixin.client;

import com.kingdomcomecombat.client.render.BloodiedTextureCache;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ArmorFeatureRenderer.class)
public class LegacyArmorFeatureRendererBloodiedTextureMixin {
    // Forge adds this method without an SRG name. Match its runtime and Yarn descriptors.
    @ModifyReturnValue(
            method = {
                    "getArmorResource(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;",
                    "getArmorResource(Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EquipmentSlot;Ljava/lang/String;)Lnet/minecraft/util/Identifier;"
            },
            at = @At("RETURN"),
            remap = false,
            require = 1
    )
    private Identifier kingdomcomecombat$useDamagedArmorTexture(
            Identifier texture, Entity entity, ItemStack stack, EquipmentSlot slot, String layer
    ) {
        if (texture == null) {
            return texture;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen != null) {
            boolean inventoryPreview = entity != null && entity == client.player
                    && (client.currentScreen instanceof InventoryScreen
                    || client.currentScreen instanceof CreativeInventoryScreen);
            if (!inventoryPreview) {
                return texture;
            }
        }
        return BloodiedTextureCache.shouldUseEquipmentTexture(stack)
                ? BloodiedTextureCache.getEquipmentTexture(texture, stack) : texture;
    }
}
