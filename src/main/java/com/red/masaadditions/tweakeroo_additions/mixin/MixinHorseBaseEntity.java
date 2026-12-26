package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WoolCarpetBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractHorse.class)
public class MixinHorseBaseEntity {
    @Redirect(method = "getControllingPassenger()Lnet/minecraft/world/entity/LivingEntity;", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/equine/AbstractHorse;isSaddled()Z"))
    public boolean spoofIsSaddled(AbstractHorse entity) {
        if (FeatureToggleExtended.TWEAK_LLAMA_STEERING.getBooleanValue() && (Object) this instanceof Llama)
        {
            ItemStack itemStack = ((Llama) (Object) this).getItemBySlot(EquipmentSlot.BODY);
            if (!itemStack.isEmpty() && Block.byItem(itemStack.getItem()) instanceof WoolCarpetBlock)
            {
                return true;
            }
        }

        return entity.isSaddled();
    }
}
