package net.panther.endersteel.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.panther.endersteel.EnderSteel;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, EnderSteel.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> GAZING_VOID =
            EFFECTS.register("gazing_void", () -> new GazingVoidEffect());

    private static class GazingVoidEffect extends MobEffect {
        private GazingVoidEffect() {
            super(MobEffectCategory.HARMFUL, 0x400C40);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return duration % 5 == 0;
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (entity.level() instanceof ServerLevel level) {
                RandomSource random = entity.getRandom();
                entity.push((random.nextDouble() - 0.5) * 0.4, 0, (random.nextDouble() - 0.5) * 0.4);
                entity.hurtMarked = true;

                for (int i = 0; i < 2; i++) {
                    level.sendParticles(ParticleTypes.PORTAL,
                            entity.getX() + (random.nextDouble() - 0.5) * 1.5,
                            entity.getY() + random.nextDouble() * 2,
                            entity.getZ() + (random.nextDouble() - 0.5) * 1.5,
                            1, 0, 0, 0, 0.1);
                }
            }
            // Returning false removes the effect, also on the client, where the overlay depends on it.
            return true;
        }
    }
}
