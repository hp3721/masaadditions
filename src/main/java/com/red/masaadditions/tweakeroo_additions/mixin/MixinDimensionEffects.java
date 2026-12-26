package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.ConfigsExtended;
import net.minecraft.client.render.DimensionEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DimensionEffects.class)
public class MixinDimensionEffects {
    @Inject(method = "getCloudsHeight", at = @At("HEAD"), cancellable = true)
    private void overrideCloudHeight(CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof DimensionEffects.Overworld) {
            cir.setReturnValue((float) ConfigsExtended.Generic.CLOUD_HEIGHT.getDoubleValue());
        }
    }
}
