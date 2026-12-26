package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.timeline.AttributeTrackSampler;
import net.minecraft.world.timeline.Timeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.renderer.item.properties.numeric.Time$TimeSource$2")
public class MixinModelPredicateProviderRegistry {
    @Redirect(method = "get(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/ItemOwner;Lnet/minecraft/util/RandomSource;)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeSystem;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/world/phys/Vec3;)Ljava/lang/Object;"))
    private Object getSkyAngle(EnvironmentAttributeSystem access, EnvironmentAttribute<?> attribute, Vec3 pos, ClientLevel world, ItemStack stack, ItemOwner context, RandomSource random) {
        if (!FeatureToggleExtended.TWEAK_OVERRIDE_SKY_TIME.getBooleanValue()) {
            return access.getValue(attribute, pos);
        }
        if (attribute != EnvironmentAttributes.SUN_ANGLE || !Minecraft.getInstance().isSameThread()) {
            return access.getValue(attribute, pos);
        }
        DimensionType type = world.dimensionType();
        for (Holder<Timeline> entry : type.timelines()) {
            Timeline timeline = entry.value();
            if (!timeline.attributes().contains(EnvironmentAttributes.SUN_ANGLE)) continue;
            AttributeTrackSampler<Float, ?> modification = timeline.createTrackSampler(EnvironmentAttributes.SUN_ANGLE, world.clockManager());
            return modification.applyTimeBased(EnvironmentAttributes.SUN_ANGLE.defaultValue(), 0);
        }
        return access.getValue(attribute, pos);
    }
}