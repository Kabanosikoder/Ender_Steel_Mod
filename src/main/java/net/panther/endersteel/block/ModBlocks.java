package net.panther.endersteel.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.panther.endersteel.EnderSteel;
import net.panther.endersteel.block.custom.EnderSteelStareBlock;

/** The matching block items are registered in {@link net.panther.endersteel.item.ModItems}. */
public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EnderSteel.MOD_ID);

    public static final DeferredBlock<EnderSteelStareBlock> ENDER_STEEL_BLOCK = BLOCKS.register("ender_steel_block",
            () -> new EnderSteelStareBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BLUE)
                    .strength(8f)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(EnderSteelStareBlock.OPEN_STATE) == EnderSteelStareBlock.OpenState.FULLY_OPEN ? 7 : 0)));

    public static final DeferredBlock<Block> ENDER_REMNANT = BLOCKS.register("ender_remnant",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.ANCIENT_DEBRIS)
                    .strength(30.0f, 1200.0f)
                    .requiresCorrectToolForDrops()));
}
