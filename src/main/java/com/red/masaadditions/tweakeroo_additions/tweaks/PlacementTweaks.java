package com.red.masaadditions.tweakeroo_additions.tweaks;

import com.red.masaadditions.tweakeroo_additions.config.ConfigsExtended;
import com.red.masaadditions.tweakeroo_additions.config.FeatureToggleExtended;
import com.red.masaadditions.tweakeroo_additions.mixin.MixinClientWorldAccessor;
import com.red.masaadditions.tweakeroo_additions.mixin.MixinPendingUpdateAccessor;
import com.red.masaadditions.tweakeroo_additions.mixin.MixinPendingUpdateManagerAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DragonEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;

public class PlacementTweaks {
    @Nullable
    public static ItemStack replacementModeUseStack = null;

    public static final ArrayList<Block> PERIMETER_OUTLINE_BLOCKS = new ArrayList<>();

    public static boolean onProcessLeftClickBlock(BlockPos pos) {
        Player player = Minecraft.getInstance().player;
        return ConfigsExtended.Disable.DISABLE_DRAGON_EGG_TELEPORTING.getBooleanValue() && player != null && !player.isCreative() && player.level().getBlockState(pos).getBlock() instanceof DragonEggBlock;
    }

    public static boolean isPositionDisallowedByPerimeterOutlineList(BlockPos pos) {
        boolean restrictionEnabled = FeatureToggleExtended.TWEAK_PERIMETER_WALL_DIG_HELPER.getBooleanValue();

        if (!restrictionEnabled)
            return false;

        ClientLevel world = Minecraft.getInstance().level;
        return world != null && PERIMETER_OUTLINE_BLOCKS.contains(world.getBlockState(world.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, pos).below()).getBlock());
    }

    public static void setPerimeterOutlineBlocks(List<String> blocks) {
        PERIMETER_OUTLINE_BLOCKS.clear();

        for (String str : blocks) {
            Block block = getBlockFromName(str);

            if (block != null)
                PERIMETER_OUTLINE_BLOCKS.add(block);
        }
    }

    @Nullable
    private static Block getBlockFromName(String name) {
        try {
            Identifier identifier = Identifier.parse(name);
            return BuiltInRegistries.BLOCK.getOptional(identifier).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    public static List<String> getReplacementModeCommands(ItemStack stack, int sequenceId) {
        ClientLevel world = Objects.requireNonNull(Minecraft.getInstance().level);
        @SuppressWarnings("resource")
        var pendingUpdateManager = ((MixinClientWorldAccessor) world).tweakermore_getPendingUpdateManager();
        var blockPosToPendingUpdate = ((MixinPendingUpdateManagerAccessor) pendingUpdateManager).getServerVerifiedStates();

        List<String> commands = new ArrayList<>();

        CompoundTag blockEntityNbt = stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA) == null ? null : stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA).copyTagWithoutId();
        for (var entry : blockPosToPendingUpdate.long2ObjectEntrySet()) {
            int sequence = ((MixinPendingUpdateAccessor) entry.getValue()).getSequence();
            if (sequence != sequenceId) {
                continue;
            }
            BlockPos pos = BlockPos.of(entry.getLongKey());
            BlockState state = world.getBlockState(pos);
            commands.add(String.format("setblock %d %d %d %s%s", pos.getX(), pos.getY(), pos.getZ(), blockStateToCommandString(state), blockEntityNbt == null ? "" : blockEntityNbt.toString()));
        }

        return commands;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> String blockStateToCommandString(BlockState state) {
        List<String> properties = new ArrayList<>();
        for (Property<?> property : state.getBlock().getStateDefinition().getProperties()) {
            T value = (T) state.getValue(property);
            if (!value.equals(state.getBlock().defaultBlockState().getValue(property))) {
                properties.add(property.getName() + "=" + ((Property<T>) property).getName(value));
            }
        }
        return String.format("%s%s", BuiltInRegistries.BLOCK.getKey(state.getBlock()), properties.isEmpty() ? "" : "[" + String.join(",", properties) + "]");
    }
}
