package com.red.masaadditions.litematica_additions.litematica_mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.red.masaadditions.litematica_additions.config.ConfigsExtended;
import com.red.masaadditions.litematica_additions.util.MiscUtils;
import fi.dy.masa.litematica.render.schematic.ChunkMeshDataSchematic;
import fi.dy.masa.litematica.render.schematic.ChunkRenderDataSchematic;
import fi.dy.masa.litematica.render.schematic.ChunkRendererSchematicVbo;
import fi.dy.masa.litematica.render.schematic.ChunkRenderDispatcherBufferPack;
import fi.dy.masa.litematica.render.schematic.block.BlockModelRendererSchematic;
import fi.dy.masa.litematica.render.schematic.block.FluidModelRendererSchematic;
import fi.dy.masa.litematica.render.schematic.block.IBlockOutputSchematic;
import fi.dy.masa.litematica.render.schematic.cache.ChunkCacheSchematic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = ChunkRendererSchematicVbo.class, remap = false)
public class MixinChunkRendererSchematicVbo {
    @Shadow
    protected ChunkCacheSchematic schematicWorldView;

    @Inject(method = "renderBlocksAndOverlay(Lfi/dy/masa/litematica/render/schematic/block/BlockModelRendererSchematic;Lfi/dy/masa/litematica/render/schematic/block/FluidModelRendererSchematic;Lnet/minecraft/core/BlockPos;Lfi/dy/masa/litematica/render/schematic/ChunkRenderDataSchematic;Lfi/dy/masa/litematica/render/schematic/ChunkMeshDataSchematic;Lfi/dy/masa/litematica/render/schematic/ChunkRenderDispatcherBufferPack;Lfi/dy/masa/litematica/render/schematic/block/IBlockOutputSchematic;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/chunk/VisGraph;)V", at = @At("HEAD"), cancellable = true)
    private void renderBlocksAndOverlay(BlockModelRendererSchematic blockModelRenderer, FluidModelRendererSchematic fluidModelRenderer, BlockPos pos, ChunkRenderDataSchematic data, ChunkMeshDataSchematic meshData, ChunkRenderDispatcherBufferPack buffers, IBlockOutputSchematic blockOutput, net.minecraft.world.phys.Vec3 cameraPos, net.minecraft.client.renderer.chunk.VisGraph occlusionDataBuilder, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        ItemStack item = player != null ? player.getMainHandItem() : ItemStack.EMPTY;
        BlockState stateSchematic = this.schematicWorldView.getBlockState(pos);
        if (ConfigsExtended.Generic.RENDER_HELD_ITEM_ONLY.getBooleanValue() && MiscUtils.checkHeldItem(item, stateSchematic)) {
            ci.cancel();
        }
    }
}
