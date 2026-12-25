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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record GravitideEffect() implements EnchantmentEntityEffect {
    public static final MapCodec<GravitideEffect> CODEC = MapCodec.unit(GravitideEffect::new);
    private static final double HIT_PULL_STRENGTH = 0.6;

    // WeakyStar proposed the idea for this enchantment, thank you :3
    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity target, Vec3 pos) {
        if (target instanceof LivingEntity victim && item.owner() instanceof Player player) {
            // Pull
            victim.setDeltaMovement(player.position().subtract(victim.position()).normalize().scale(HIT_PULL_STRENGTH));
            victim.hurtMarked = true;

            level.sendParticles(ParticleTypes.PORTAL,
                    victim.getX(), victim.getY() + victim.getBbHeight() * 0.5, victim.getZ(),
                    5, 0.2, 0.2, 0.2, 0.1);

            if (victim.isDeadOrDying()) {
                applyKillEffect(level, player, enchantmentLevel);
            }
        }
    }

    private static void applyKillEffect(ServerLevel level, Player player, int enchantmentLevel) {
        double radius = enchantmentLevel == 1 ? 4.0 : 6.0;
        double pullStrength = enchantmentLevel == 1 ? 0.7 : 0.9;

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.75f, 0.25f);

        // Get all entities in radius
        AABB box = new AABB(player.position(), player.position()).inflate(radius);
        // Apply pull effect to all entities
        for (Entity entity : level.getEntities(player, box)) {
            if (entity instanceof LivingEntity) {
                Vec3 toPlayer = player.position().subtract(entity.position());
                double distanceFactor = 1.0 - (toPlayer.length() / radius); // Stronger pull when closer
                double strength = pullStrength * (0.5 + distanceFactor * 0.5);

                entity.setDeltaMovement(toPlayer.normalize().scale(strength));
                entity.hurtMarked = true;

                level.sendParticles(ParticleTypes.PORTAL,
                        entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                        12, 0.3, 0.3, 0.3, 0.5);
            }
        }

        for (int i = 0; i < 20; i++) {
            double angle = i * Math.PI * 2 / 20;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    player.getX() + Math.cos(angle) * radius * 0.8,
                    player.getY() + 0.5,
                    player.getZ() + Math.sin(angle) * radius * 0.8,
                    1, 0, 0, 0, 0.1);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
