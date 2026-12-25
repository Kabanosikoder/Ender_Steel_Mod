package net.panther.endersteel.enchantment;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.panther.endersteel.EnderSteel;
import net.panther.endersteel.enchantment.effect.EnderStreakEffect;
import net.panther.endersteel.enchantment.effect.GazingVoidEffect;
import net.panther.endersteel.enchantment.effect.GravitideEffect;
import net.panther.endersteel.enchantment.effect.PhantomHarvestEffect;
import net.panther.endersteel.enchantment.effect.RepulsiveShriekEffect;
import net.panther.endersteel.enchantment.effect.VoidStrikeEffect;

public class ModEnchantmentEffects {
    public static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENTITY_EFFECTS =
            DeferredRegister.create(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, EnderSteel.MOD_ID);

    static {
        ENTITY_EFFECTS.register("gazing_void", () -> GazingVoidEffect.CODEC);
        ENTITY_EFFECTS.register("void_strike", () -> VoidStrikeEffect.CODEC);
        ENTITY_EFFECTS.register("ender_streak", () -> EnderStreakEffect.CODEC);
        ENTITY_EFFECTS.register("phantom_harvest", () -> PhantomHarvestEffect.CODEC);
        ENTITY_EFFECTS.register("repulsive_shriek", () -> RepulsiveShriekEffect.CODEC);
        ENTITY_EFFECTS.register("gravitide", () -> GravitideEffect.CODEC);
    }
}
