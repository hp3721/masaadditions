package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.ConfigsExtended;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class MixinSlimeBlock {
    @Inject(method = "getBlockBounciness(Lnet/minecraft/world/level/block/Block;)D", at = @At("HEAD"), cancellable = true)
    private void onGetBlockBounciness(Block block, CallbackInfoReturnable<Double> cir) {
        if (ConfigsExtended.Disable.DISABLE_SLIME_BLOCK_BOUNCING.getBooleanValue() && block instanceof SlimeBlock && (Object) this instanceof Player) {
            cir.setReturnValue(0.0D);
        }
    }

    @Redirect(method = "checkFallDamage(DZLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;fallOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;D)V"))
    private void handleFallDamage(Block block, Level world, BlockState state, BlockPos pos, Entity entity, double distance) {
        if (ConfigsExtended.Disable.DISABLE_SLIME_BLOCK_BOUNCING.getBooleanValue() && block instanceof SlimeBlock && entity instanceof Player && !entity.isSuppressingBounce()) {
            entity.causeFallDamage(distance, 1.0F, entity.damageSources().fall());
            return;
        }

        block.fallOn(world, state, pos, entity, distance);
    }
}
