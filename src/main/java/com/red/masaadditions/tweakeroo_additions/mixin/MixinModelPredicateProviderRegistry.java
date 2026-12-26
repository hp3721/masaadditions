package com.red.masaadditions.tweakeroo_additions.mixin;

import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.render.item.property.numeric.TimeProperty$Source$2")
public class MixinModelPredicateProviderRegistry {
    @Redirect(method = "Lnet/minecraft/client/render/item/property/numeric/TimeProperty$Source$2;getAngle(Lnet/minecraft/client/world/ClientWorld;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/HeldItemContext;Lnet/minecraft/util/math/random/Random;)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;getSkyAngle(F)F"))
    private float getSkyAngle(ClientWorld clientWorld, float tickDelta) {
        return clientWorld.getDimension().getSkyAngle(clientWorld.getLevelProperties().getTimeOfDay());
    }
}