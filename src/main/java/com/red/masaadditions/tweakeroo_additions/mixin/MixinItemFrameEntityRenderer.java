package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.ConfigsExtended;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemFrameEntityRenderer;
import net.minecraft.client.render.entity.state.ItemFrameEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.ItemFrameEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemFrameEntityRenderer.class)
public class MixinItemFrameEntityRenderer {
    private ItemFrameEntityRenderState itemFrameEntity;

    @Inject(method = "render", at = @At(value = "HEAD"))
    private void disableItemFrameFrameRendering(ItemFrameEntityRenderState itemFrameEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, CameraRenderState cameraRenderState, CallbackInfo ci) {
        this.itemFrameEntity = itemFrameEntityRenderState;
    }

    @Redirect(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/entity/state/ItemFrameEntityRenderState;invisible:Z"))
    private boolean disableItemFrameFrameRendering(ItemFrameEntityRenderState itemFrameEntityRenderState) {
        return ConfigsExtended.Disable.DISABLE_ITEM_FRAME_FRAME_RENDERING.getBooleanValue() && (itemFrameEntity.mapId != null || !itemFrameEntity.itemRenderState.isEmpty()) || itemFrameEntityRenderState.invisible;
    }
}
