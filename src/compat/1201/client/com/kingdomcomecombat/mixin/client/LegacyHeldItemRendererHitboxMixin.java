package com.kingdomcomecombat.mixin.client;

import com.kingdomcomecombat.client.collision.ClientItemHitboxCache;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures the matrix after vanilla has applied the item's display transform. */
@Mixin(ItemRenderer.class)
public class LegacyHeldItemRendererHitboxMixin {
    @Inject(
            method = "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V",
            at = {
                    @At(value = "INVOKE",
                            target = "Lnet/minecraft/client/render/model/json/Transformation;apply(ZLnet/minecraft/client/util/math/MatrixStack;)V",
                            shift = At.Shift.AFTER),
                    @At(value = "INVOKE",
                            target = "Lnet/minecraftforge/client/ForgeHooksClient;handleCameraTransforms(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/model/BakedModel;Lnet/minecraft/client/render/model/json/ModelTransformationMode;Z)Lnet/minecraft/client/render/model/BakedModel;",
                            shift = At.Shift.AFTER, remap = false),
                    @At(value = "INVOKE",
                            target = "Lnet/minecraftforge/client/ForgeHooksClient;handleCameraTransforms(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemDisplayContext;Z)Lnet/minecraft/client/resources/model/BakedModel;",
                            shift = At.Shift.AFTER, remap = false)
            }
    )
    private void kingdomcomecombat$captureRenderedWeapon(
            ItemStack stack, ModelTransformationMode mode, boolean leftHanded,
            MatrixStack matrices, VertexConsumerProvider vertices, int light, int overlay,
            BakedModel model, CallbackInfo ci) {
        ClientItemHitboxCache.captureItemModel(matrices);
    }
}
