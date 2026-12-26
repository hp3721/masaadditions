package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.block.Block;
import net.minecraft.block.DyedCarpetBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractHorseEntity.class)
public class MixinHorseBaseEntity {
    @Redirect(method = "getControllingPassenger()Lnet/minecraft/entity/LivingEntity;", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/AbstractHorseEntity;hasSaddleEquipped()Z"))
    public boolean spoofIsSaddled(AbstractHorseEntity entity) {
        if (FeatureToggleExtended.TWEAK_LLAMA_STEERING.getBooleanValue() && (Object) this instanceof LlamaEntity)
        {
            ItemStack itemStack = ((LlamaEntity) (Object) this).getEquippedStack(EquipmentSlot.BODY);
            if (!itemStack.isEmpty() && Block.getBlockFromItem(itemStack.getItem()) instanceof DyedCarpetBlock)
            {
                return true;
            }
        }

        return entity.hasSaddleEquipped();
    }
}
