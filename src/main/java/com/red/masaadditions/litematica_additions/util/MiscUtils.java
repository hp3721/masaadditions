package com.red.masaadditions.litematica_additions.util;

import com.red.masaadditions.litematica_additions.mixin.MixinFlowerPotBlockAccessor;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.material.Fluids;
import java.util.*;

public class MiscUtils {
    static final Item[] IGNORED_ITEMS_VALUES = new Item[] { Items.PISTON, Items.STICKY_PISTON, Items.WATER_BUCKET, Items.POTION, Items.LAVA_BUCKET, Items.POWDER_SNOW_BUCKET, Items.FLINT_AND_STEEL, Items.FIRE_CHARGE };
    public static final Set<Item> IGNORED_ITEMS = new HashSet<>(Arrays.asList(IGNORED_ITEMS_VALUES));

    public static class ButtonListenerOpenFolder implements IButtonActionListener {
        @Override
        public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
            Util.getPlatform().openPath(DataManager.getSchematicsBaseDirectory());
        }
    }

    // TODO: Refactor
    public static boolean checkHeldItem(ItemStack heldItemStack, BlockState stateSchematic) {
        Item heldItem = heldItemStack.getItem();
        boolean match = false;
        if (heldItemStack.isEmpty()) {
            return false;
        } else if (stateSchematic.getBlock() == Blocks.PISTON_HEAD || stateSchematic.getBlock() == Blocks.MOVING_PISTON) {
            match = heldItem == (stateSchematic.getValue(BlockStateProperties.PISTON_TYPE) == PistonType.DEFAULT ? Blocks.PISTON : Blocks.STICKY_PISTON).asItem();
        } else if (stateSchematic.getFluidState().getType() == Fluids.WATER || stateSchematic.getFluidState().getType() == Fluids.FLOWING_WATER) {
            match = heldItem == Items.WATER_BUCKET;
        } else if (stateSchematic.getBlock() == Blocks.WATER_CAULDRON) {
            match = heldItem == Items.POTION && heldItemStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER) || (stateSchematic.getValue(LayeredCauldronBlock.LEVEL) == 3 && heldItem == Items.WATER_BUCKET);
        } else if (stateSchematic.getFluidState().getType() == Fluids.LAVA || stateSchematic.getFluidState().getType() == Fluids.FLOWING_LAVA || stateSchematic.getBlock() == Blocks.LAVA_CAULDRON) {
            match = heldItem == Items.LAVA_BUCKET;
        } else if (stateSchematic.getBlock() == Blocks.POWDER_SNOW || stateSchematic.getBlock() == Blocks.POWDER_SNOW_CAULDRON) {
            match = heldItem == Items.POWDER_SNOW_BUCKET;
        } else if (stateSchematic.getBlock() == Blocks.NETHER_PORTAL) {
            match = heldItem == Items.FLINT_AND_STEEL || heldItem == Items.FIRE_CHARGE;
        } else if (stateSchematic.getBlock() instanceof FlowerPotBlock) {
            match = heldItem == ((MixinFlowerPotBlockAccessor)stateSchematic.getBlock()).getContent().asItem() || heldItem == Items.FLOWER_POT;
        } else if (stateSchematic.getBlock() instanceof SimpleWaterloggedBlock && stateSchematic.getValue(BlockStateProperties.WATERLOGGED)) {
            match = heldItem == Items.WATER_BUCKET;
        }
        return !match && (Item.BY_BLOCK.containsValue(heldItem) || IGNORED_ITEMS.contains(heldItem)) && heldItem != stateSchematic.getBlock().asItem();
    }
}
