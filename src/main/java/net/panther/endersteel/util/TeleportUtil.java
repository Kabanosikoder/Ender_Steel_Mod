package net.panther.endersteel.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Set;

public class TeleportUtil {
    private static final RandomSource random = RandomSource.create();
    // Maximum blocks to search up/down
    private static final int MAX_SEARCH_UP = 8;
    private static final int MAX_SEARCH_DOWN = 4;
    private static final int MAX_ATTEMPTS = 10;

    /**
     * Teleports an entity randomly within a radius
     * @param entity The entity to teleport
     * @param radius The radius to teleport within
     * @return true if teleport was successful
     */
    public static boolean teleportRandomly(Entity entity, double radius) {
        return teleportRandomly(entity, radius, true);
    }

    public static boolean teleportRandomly(Entity entity, double radius, boolean addGlowingEffect) {
        if (entity == null || !(entity.level() instanceof ServerLevel level)) return false;

        int startY = entity.getBlockY();

        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            double theta = random.nextDouble() * 2 * Math.PI;
            // Try to find a valid position, starting at current Y and searching up first
            BlockPos.MutableBlockPos checkPos = BlockPos.containing(
                    entity.getX() + radius * Math.cos(theta),
                    startY,
                    entity.getZ() + radius * Math.sin(theta)).mutable();

            // First try going up
            for (int y = 0; y <= MAX_SEARCH_UP; y++) {
                if (tryTeleportTo(level, entity, checkPos.setY(startY + y), radius, addGlowingEffect)) {
                    return true;
                }
            }

            // Only if it can't go up, try going down a shorter distance
            for (int y = 1; y <= MAX_SEARCH_DOWN; y++) {
                if (tryTeleportTo(level, entity, checkPos.setY(startY - y), radius, addGlowingEffect)) {
                    return true;
                }
            }
        }

        return false; // If it couldn't find a valid spot after max attempts
    }

    private static boolean tryTeleportTo(ServerLevel level, Entity entity, BlockPos pos, double radius, boolean addGlowingEffect) {
        if (!isValidTeleportSpot(level, pos)) {
            return false;
        }

        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;
        // Distance checks
        double dx = x - entity.getX();
        double dz = z - entity.getZ();
        if (dx * dx + dz * dz > radius * radius) {
            return false;
        }

        entity.teleportTo(level, x, pos.getY(), z, Set.of(), entity.getYRot(), entity.getXRot());
        if (addGlowingEffect && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false, false));
        }
        playTeleportEffects(entity);
        return true;
    }

    /**
     * Checks if a position is valid for teleporting
     * A valid position has solid ground below and 2 air blocks above
     * @param level The level to check in
     * @param pos The position to check
     * @return true if the position is valid for teleporting
     */
    private static boolean isValidTeleportSpot(Level level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid() &&
                level.getBlockState(pos).isAir() &&
                level.getBlockState(pos.above()).isAir();
    }

    /**
     * Plays teleport effects at the entity's location
     * @param entity The entity to play effects for
     */
    public static void playTeleportEffects(Entity entity) {
        if (!(entity.level() instanceof ServerLevel level)) return;

        // Play enderman teleport sound
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);

        for (int i = 0; i < 32; i++) {
            level.sendParticles(
                    ParticleTypes.DRAGON_BREATH,
                    entity.getX(),
                    entity.getY() + random.nextDouble() * 2.0,
                    entity.getZ(),
                    1,
                    random.nextDouble() - 0.5,
                    random.nextDouble() - 0.5,
                    random.nextDouble() - 0.5,
                    0.1
            );
        }
    }
}
