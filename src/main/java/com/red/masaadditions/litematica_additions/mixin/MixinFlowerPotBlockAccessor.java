package com.red.masaadditions.litematica_additions.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;

@Mixin(FlowerPotBlock.class)
public interface MixinFlowerPotBlockAccessor {
    @Accessor("POTTED_BY_CONTENT")
    static Map<Block, Block> getContentToPotted() {
        throw new AssertionError();
    }

    @Accessor("potted")
    Block getContent();
}
