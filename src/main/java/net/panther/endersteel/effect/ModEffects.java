package net.panther.endersteel.effect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.panther.endersteel.EnderSteel;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, EnderSteel.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> GAZING_VOID =
            EFFECTS.register("gazing_void", () -> new GazingVoidEffect());

    // TODO Phase 4: port the tick behavior (shake and portal particles).
    private static class GazingVoidEffect extends MobEffect {
        private GazingVoidEffect() {
            super(MobEffectCategory.HARMFUL, 0x400C40);
        }
    }
}
