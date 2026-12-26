package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import com.red.masaadditions.tweakeroo_additions.util.MiscUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(value = EquippableComponent.class)
public abstract class MixinEquipment {
    @Inject(method = "equip", at = @At(value = "FIELD", target = "Lnet/minecraft/util/ActionResult;FAIL:Lnet/minecraft/util/ActionResult$Fail;"), cancellable = true)
    private static void use(ItemStack itemStack, PlayerEntity user, CallbackInfoReturnable<ActionResult> cir) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (!FeatureToggleExtended.TWEAK_FORCE_SWAP_GEAR.getBooleanValue() || !user.isSneaking() || itemStack != user.getMainHandStack() || mc.interactionManager == null || user.currentScreenHandler != user.playerScreenHandler) {
            return;
        }

        EquippableComponent equippableComponent = itemStack.getOrDefault(DataComponentTypes.EQUIPPABLE, null);
        if (equippableComponent == null) {
            return;
        }

        int slot = MiscUtils.getSlotNumberForEquipmentSlot(equippableComponent.slot());
        if (slot < 0) return;

        mc.interactionManager.clickSlot(user.playerScreenHandler.syncId, slot, user.getInventory().getSelectedSlot(), SlotActionType.SWAP, user);
        cir.setReturnValue(ActionResult.SUCCESS);
    }
}
