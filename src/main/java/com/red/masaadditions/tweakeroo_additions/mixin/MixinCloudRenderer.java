package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.ConfigsExtended;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CloudRenderer.class)
public class MixinCloudRenderer {
    @ModifyVariable(
            method = "prepare(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1)
    private float modifyCloudHeight(float cloudsHeight) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && level.dimension() == Level.OVERWORLD) {
            return (float) ConfigsExtended.Generic.CLOUD_HEIGHT.getDoubleValue() + 0.33f;
        }

        return cloudsHeight;
    }
}
