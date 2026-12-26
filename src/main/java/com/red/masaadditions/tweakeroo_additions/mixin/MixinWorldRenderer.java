package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.ConfigsExtended;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(WorldRenderer.class)
public class MixinWorldRenderer {
    @Shadow private ClientWorld world;

    @ModifyArg(
            method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/WorldRenderer;renderClouds(Lnet/minecraft/client/render/FrameGraphBuilder;Lnet/minecraft/client/option/CloudRenderMode;Lnet/minecraft/util/math/Vec3d;JFIF)V"),
            index = 6)
    private float modifyCloudHeight(float cloudsHeight) {
        if (this.world != null && this.world.getRegistryKey() == World.OVERWORLD) {
            return (float) ConfigsExtended.Generic.CLOUD_HEIGHT.getDoubleValue() + 0.33f;
        }

        return cloudsHeight;
    }
}
