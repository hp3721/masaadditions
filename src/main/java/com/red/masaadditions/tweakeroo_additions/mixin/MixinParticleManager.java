package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.ConfigsExtended;
import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import com.red.masaadditions.tweakeroo_additions.util.MiscUtils;
import fi.dy.masa.tweakeroo.config.Configs;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(ClientWorld.class)
public class MixinParticleManager {

    // From 1.12 Tweakeroo by Masa
    @Inject(method = "addBlockBreakParticles", at = @At("HEAD"), cancellable = true)
    private void onAddBlockDestroyEffects1(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!Configs.Disable.DISABLE_BLOCK_BREAK_PARTICLES.getBooleanValue() && FeatureToggleExtended.TWEAK_BLOCK_BREAKING_PARTICLES.getBooleanValue()) {
            MiscUtils.addCustomBlockBreakingParticles(MinecraftClient.getInstance().particleManager, (ClientWorld) (Object) this, ((ClientWorld) (Object) this).getRandom(), pos, state);
            ci.cancel();
        }
    }

    @Inject(method = "spawnBlockBreakingParticle", at = @At("HEAD"), cancellable = true)
    private void onAddBlockDestroyEffects2(BlockPos pos, Direction direction, CallbackInfo ci) {
        if (ConfigsExtended.Disable.DISABLE_BLOCK_ATTACKED_PARTICLES.getBooleanValue()) {
            ci.cancel();
        }
    }
}
