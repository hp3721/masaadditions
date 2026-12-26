package com.red.masaadditions.tweakeroo_additions.mixin;

import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HeldItemContext;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.WorldEnvironmentAttributeAccess;
import net.minecraft.world.attribute.timeline.Timeline;
import net.minecraft.world.attribute.timeline.TrackAttributeModification;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.render.item.property.numeric.TimeProperty$Source$2")
public class MixinModelPredicateProviderRegistry {
    @Redirect(method = "Lnet/minecraft/client/render/item/property/numeric/TimeProperty$Source$2;getAngle(Lnet/minecraft/client/world/ClientWorld;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/HeldItemContext;Lnet/minecraft/util/math/random/Random;)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/WorldEnvironmentAttributeAccess;getAttributeValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/util/math/Vec3d;)Ljava/lang/Object;"))
    private Object getSkyAngle(WorldEnvironmentAttributeAccess access, EnvironmentAttribute<?> attribute, Vec3d pos, ClientWorld world, ItemStack stack, HeldItemContext context, Random random) {
        if (!FeatureToggleExtended.TWEAK_OVERRIDE_SKY_TIME.getBooleanValue()) {
            return access.getAttributeValue(attribute, pos);
        }
        if (attribute != EnvironmentAttributes.SUN_ANGLE_VISUAL || !MinecraftClient.getInstance().isOnThread()) {
            return access.getAttributeValue(attribute, pos);
        }
        DimensionType type = world.getDimension();
        for (RegistryEntry<Timeline> entry : type.timelines()) {
            Timeline timeline = entry.value();
            if (!timeline.getAttributes().contains(EnvironmentAttributes.SUN_ANGLE_VISUAL)) continue;
            TrackAttributeModification<Float, ?> modification = timeline.getModification(EnvironmentAttributes.SUN_ANGLE_VISUAL, world::getTimeOfDay);
            return modification.applyTimeBased(EnvironmentAttributes.SUN_ANGLE_VISUAL.getDefaultValue(), 0);
        }
        return access.getAttributeValue(attribute, pos);
    }
}