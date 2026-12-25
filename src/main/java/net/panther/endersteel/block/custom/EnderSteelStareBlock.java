package net.panther.endersteel.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.panther.endersteel.EnderSteel;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

// THIS BLOCK IS VERY """EYE""" OPENING AHAHAHAH GET IT?
// DO YOU FCUKING GET IT? I'M GOING CRAZY BECAUSE OF THIS ONE BLOCK
// Raycasting hell

public class EnderSteelStareBlock extends Block {
    public static final EnumProperty<OpenState> OPEN_STATE = EnumProperty.create("open_state", OpenState.class);

    private static final Set<BlockPos> blocksBeingLookedAt = new HashSet<>();
    private static final Map<BlockPos, Map<ServerPlayer, Integer>> staringTicks = new HashMap<>();
    // private static final int STARING_CONTEST_TICKS = 2400;
    private static final float RAYCAST_RANGE = 20.0f;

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

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(OPEN_STATE) == OpenState.FULLY_OPEN ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(OPEN_STATE) == OpenState.FULLY_OPEN ? 15 : 0;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide) {
            boolean hasAdjacentRedstone = hasAdjacentRedstoneBlock(level, pos);
            OpenState currentState = state.getValue(OPEN_STATE);

            if (hasAdjacentRedstone && currentState == OpenState.CLOSED) {
                level.setBlockAndUpdate(pos, state.setValue(OPEN_STATE, OpenState.FULLY_OPEN));
            } else if (!hasAdjacentRedstone && currentState == OpenState.FULLY_OPEN && !blocksBeingLookedAt.contains(pos)) {
                level.setBlockAndUpdate(pos, state.setValue(OPEN_STATE, OpenState.CLOSED));
            }
        }
    }

    private static boolean hasAdjacentRedstoneBlock(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).is(Blocks.REDSTONE_BLOCK)) {
                return true;
            }
        }
        return false;
    }

    public static class LookAtBlockHandler {
        public static void register(IEventBus gameEventBus) {
            gameEventBus.addListener(LookAtBlockHandler::onServerTick);
        }

        private static void onServerTick(ServerTickEvent.Post event) {
            tick(event.getServer().getPlayerList().getPlayers());
        }

        public static void tick(Iterable<ServerPlayer> players) {
            for (ServerPlayer player : players) {
                handlePlayerLookingAtBlocks(player);
            }
            handleBlocksNoLongerLookedAt(players);
        }

        private static void handlePlayerLookingAtBlocks(ServerPlayer player) {
            BlockHitResult hitResult = rayTrace(player);
            if (hitResult.getType() != HitResult.Type.BLOCK) {
                return;
            }

            BlockPos blockPos = hitResult.getBlockPos();
            BlockState blockState = player.level().getBlockState(blockPos);

            if (blockState.getBlock() instanceof EnderSteelStareBlock) {
                blocksBeingLookedAt.add(blockPos);
                staringTicks.computeIfAbsent(blockPos, k -> new HashMap<>()).merge(player, 1, Integer::sum);

                OpenState currentState = blockState.getValue(OPEN_STATE);
                OpenState nextState = currentState == OpenState.CLOSED ? OpenState.PARTLY_OPEN : OpenState.FULLY_OPEN;

                if (currentState != nextState) {
                    EnderSteel.LOGGER.debug("Changing state from {} to {}", currentState, nextState);
                    player.level().setBlockAndUpdate(blockPos, blockState.setValue(OPEN_STATE, nextState));
                }
            }
        }

        private static void handleBlocksNoLongerLookedAt(Iterable<ServerPlayer> players) {
            Set<BlockPos> toRemove = new HashSet<>();

            for (BlockPos blockPos : blocksBeingLookedAt) {
                boolean isBeingLookedAt = false;

                for (ServerPlayer player : players) {
                    if (rayTrace(player).getBlockPos().equals(blockPos)) {
                        isBeingLookedAt = true;
                        break;
                    }
                }
                if (!isBeingLookedAt) {
                    toRemove.add(blockPos);
                    staringTicks.remove(blockPos);
                }
            }

            for (BlockPos blockPos : toRemove) {
                blocksBeingLookedAt.remove(blockPos);

                for (ServerPlayer player : players) {
                    Level level = player.level();
                    BlockState blockState = level.getBlockState(blockPos);

                    // Only close the eye if there's no adjacent redstone block
                    if (blockState.getBlock() instanceof EnderSteelStareBlock
                            && blockState.getValue(OPEN_STATE) != OpenState.CLOSED
                            && !hasAdjacentRedstoneBlock(level, blockPos)) {
                        EnderSteel.LOGGER.debug("Closing eye at {}", blockPos);
                        level.setBlockAndUpdate(blockPos, blockState.setValue(OPEN_STATE, OpenState.CLOSED));
                    }
                }
            }
        }

        private static BlockHitResult rayTrace(ServerPlayer player) {
            return (BlockHitResult) player.pick(RAYCAST_RANGE, 1.0f, false);
        }
    }
}
