package com.red.masaadditions.tweakeroo_additions.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map;
import net.minecraft.client.KeyMapping;

@Mixin(KeyMapping.class)
public interface MixinKeyBindingAccessor {
    @Accessor("MAP")
    static Map<InputConstants.Key, KeyMapping> getKeyToBindings() {
        throw new AssertionError();
    }
}