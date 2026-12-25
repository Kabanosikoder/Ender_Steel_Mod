package net.panther.endersteel.enchantment.effect;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record EnderStreakEffect() implements EnchantmentEntityEffect {
    public static final MapCodec<EnderStreakEffect> CODEC = MapCodec.unit(EnderStreakEffect::new);

    private static final Map<UUID, StreakData> playerStreaks = new HashMap<>();
    private static final int STREAK_TIMEOUT_TICKS = 60; // 3 seconds
    private static final float DAMAGE_PER_STREAK = 2;

    private record StreakData(int streak, long lastHitTime) {}

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity target, Vec3 pos) {
        if (target instanceof LivingEntity victim && item.owner() instanceof Player player) {
            long currentTime = level.getGameTime();
            StreakData currentStreak = playerStreaks.getOrDefault(player.getUUID(), new StreakData(0, currentTime));

            int newStreak = currentTime - currentStreak.lastHitTime() > STREAK_TIMEOUT_TICKS
                    ? 1 // Reset streak
                    : currentStreak.streak() + 1;
            playerStreaks.put(player.getUUID(), new StreakData(newStreak, currentTime));

            float bonusDamage = DAMAGE_PER_STREAK * (newStreak - 1); // -1 so first hit has no bonus
            if (bonusDamage > 0) {
                victim.hurt(level.damageSources().playerAttack(player), bonusDamage);
            }

            level.sendParticles(ParticleTypes.PORTAL,
                    victim.getX(), victim.getY() + 1, victim.getZ(),
                    Math.min(5 * newStreak, 30), 0.2, 0.2, 0.2, 0.1);

            float pitch = Math.min(1.0f + (newStreak * 0.1f), 2.0f);
            level.playSound(null, pos.x(), pos.y(), pos.z(),
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5f, pitch);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
