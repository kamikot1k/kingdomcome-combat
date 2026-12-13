package com.kingdomcomecombat.mixin;

import com.kingdomcomecombat.item.ModItems;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {"net.minecraft.screen.PlayerScreenHandler$1", "net.minecraft.world.inventory.InventoryMenu$1"})
public class ArmorSlotBandageMixin {
    @Inject(method = {"canInsert", "m_5857_"}, at = @At("HEAD"), cancellable = true)
    private void kingdomComeCombat$allowBandageInArmorSlots(
            ItemStack stack,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (stack.isOf(ModItems.BANDAGE) && ((net.minecraft.screen.slot.Slot) (Object) this).getIndex() != EquipmentSlot.FEET.getOffsetEntitySlotId(36)) {
            cir.setReturnValue(true);
        }
    }
}
