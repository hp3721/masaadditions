package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.ConfigsExtended;
import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.WorldEnvironmentAttributeAccess;
import net.minecraft.world.attribute.timeline.Timeline;
import net.minecraft.world.attribute.timeline.TrackAttributeModification;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(WorldEnvironmentAttributeAccess.Builder.class)
public class MixinWorldAccess {
    @ModifyArg(method = "addModificationFromTimeline(Lnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/world/attribute/EnvironmentAttribute;Ljava/util/function/LongSupplier;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/timeline/Timeline;getModification(Lnet/minecraft/world/attribute/EnvironmentAttribute;Ljava/util/function/LongSupplier;)Lnet/minecraft/world/attribute/timeline/TrackAttributeModification;"), index = 1)
    private <Value> java.util.function.LongSupplier tweakSkyTime(EnvironmentAttribute<Value> attribute, java.util.function.LongSupplier original) {
        if (attribute != EnvironmentAttributes.SUN_ANGLE_VISUAL && attribute != EnvironmentAttributes.MOON_ANGLE_VISUAL && attribute != EnvironmentAttributes.STAR_ANGLE_VISUAL && attribute != EnvironmentAttributes.MOON_PHASE_VISUAL) {
            return original;
        }
        return () -> FeatureToggleExtended.TWEAK_OVERRIDE_SKY_TIME.getBooleanValue() && MinecraftClient.getInstance().isOnThread() ? ConfigsExtended.Generic.SKY_TIME_OVERRIDE.getIntegerValue() : original.getAsLong();
    }
}