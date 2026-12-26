package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.ConfigsExtended;
import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EnvironmentAttributeSystem.Builder.class)
public class MixinWorldAccess {
    @ModifyArg(method = "addTimelineLayerForAttribute(Lnet/minecraft/core/Holder;Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/world/clock/ClockManager;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/timeline/Timeline;createTrackSampler(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/world/clock/ClockManager;)Lnet/minecraft/world/timeline/AttributeTrackSampler;"), index = 1)
    private <Value> net.minecraft.world.clock.ClockManager tweakSkyTime(EnvironmentAttribute<Value> attribute, net.minecraft.world.clock.ClockManager original) {
        if (attribute != EnvironmentAttributes.SUN_ANGLE && attribute != EnvironmentAttributes.MOON_ANGLE && attribute != EnvironmentAttributes.STAR_ANGLE && attribute != EnvironmentAttributes.MOON_PHASE) {
            return original;
        }
        return worldClock -> {
            net.minecraft.world.clock.ClockInstance originalInstance = original.getInstance(worldClock);
            return new net.minecraft.world.clock.ClockInstance() {
                @Override
                public long totalTicks() {
                    return FeatureToggleExtended.TWEAK_OVERRIDE_SKY_TIME.getBooleanValue() && Minecraft.getInstance().isSameThread() ? ConfigsExtended.Generic.SKY_TIME_OVERRIDE.getIntegerValue() : originalInstance.totalTicks();
                }

                @Override
                public float partialTick() {
                    return originalInstance.partialTick();
                }

                @Override
                public float rate() {
                    return originalInstance.rate();
                }

                @Override
                public boolean isPaused() {
                    return originalInstance.isPaused();
                }
            };
        };
    }
}