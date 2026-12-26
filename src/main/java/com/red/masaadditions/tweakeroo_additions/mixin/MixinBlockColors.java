package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;
import java.util.List;

@Mixin(BlockColors.class)
public class MixinBlockColors {
    // From UsefulMod by nessie
    @Inject(method = "getTintSources", at = @At("RETURN"), cancellable = true)
    private void getTintSources(BlockState state, CallbackInfoReturnable<List<BlockTintSource>> cir) {
        if (!(state.getBlock() instanceof LeavesBlock)) {
            return;
        }

        List<BlockTintSource> original = cir.getReturnValue();
        if (original == null || original.isEmpty()) {
            return;
        }

        List<BlockTintSource> tinted = new ArrayList<>(original.size());
        for (BlockTintSource source : original) {
            tinted.add(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return source.color(state);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter world, BlockPos pos) {
                if (pos == null || !FeatureToggleExtended.TWEAK_RAINBOW_LEAVES.getBooleanValue()) {
                    return source.colorInWorld(state, world, pos);
                }

                final int sc = 1024;
                final float hue = MixinBlockColors.this.dist(pos.getX(), 32 * pos.getY(), pos.getX() + pos.getZ()) % sc / sc;
                return Color.HSBtoRGB(hue, 0.7F, 1F);
            }

            @Override
            public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter world, BlockPos pos) {
                return source.colorAsTerrainParticle(state, world, pos);
            }

            @Override
            public java.util.Set<net.minecraft.world.level.block.state.properties.Property<?>> relevantProperties() {
                return source.relevantProperties();
            }
        });
        }

        cir.setReturnValue(tinted);
    }

    @Unique
    private float dist(int x, int y, int z) {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }
}