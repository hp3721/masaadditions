package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import com.red.masaadditions.tweakeroo_additions.util.MiscUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(value = Equippable.class)
public abstract class MixinEquipment {
    @Inject(method = "swapWithEquipmentSlot", at = @At(value = "FIELD", target = "Lnet/minecraft/world/InteractionResult;FAIL:Lnet/minecraft/world/InteractionResult$Fail;"), cancellable = true)
    private static void use(ItemStack itemStack, Player user, CallbackInfoReturnable<InteractionResult> cir) {
        Minecraft mc = Minecraft.getInstance();

        if (!FeatureToggleExtended.TWEAK_FORCE_SWAP_GEAR.getBooleanValue() || !user.isShiftKeyDown() || itemStack != user.getMainHandItem() || mc.gameMode == null || user.containerMenu != user.inventoryMenu) {
            return;
        }

        Equippable equippableComponent = itemStack.getOrDefault(DataComponents.EQUIPPABLE, null);
        if (equippableComponent == null) {
            return;
        }

        int slot = MiscUtils.getSlotNumberForEquipmentSlot(equippableComponent.slot());
        if (slot < 0) return;

        mc.gameMode.handleContainerInput(user.inventoryMenu.containerId, slot, user.getInventory().getSelectedSlot(), ContainerInput.SWAP, user);
        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
