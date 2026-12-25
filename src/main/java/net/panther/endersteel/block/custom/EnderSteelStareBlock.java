package net.panther.endersteel.block.custom;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

// THIS BLOCK IS VERY """EYE""" OPENING AHAHAHAH GET IT?
// DO YOU FCUKING GET IT? I'M GOING CRAZY BECAUSE OF THIS ONE BLOCK
// Raycasting hell

// TODO Phase 4: port the look-at handling and the redstone signal.
public class EnderSteelStareBlock extends Block {
    public static final EnumProperty<OpenState> OPEN_STATE = EnumProperty.create("open_state", OpenState.class);

    public EnderSteelStareBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(OPEN_STATE, OpenState.CLOSED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN_STATE);
    }

    public enum OpenState implements StringRepresentable {
        CLOSED("closed"),
        PARTLY_OPEN("partly_open"),
        FULLY_OPEN("fully_open");

        private final String name;

        OpenState(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
