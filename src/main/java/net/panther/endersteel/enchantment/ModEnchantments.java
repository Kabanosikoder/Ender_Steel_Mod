package net.panther.endersteel.enchantment;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.panther.endersteel.EnderSteel;
import org.jetbrains.annotations.Nullable;

/** The enchantments themselves are defined in {@code data/endersteel/enchantment}. */
public class ModEnchantments {
    public static final ResourceKey<Enchantment> GAZING_VOID = key("gazing_void");
    public static final ResourceKey<Enchantment> VOID_STRIKE = key("void_strike");
    public static final ResourceKey<Enchantment> ENDER_STREAK = key("ender_streak");
    public static final ResourceKey<Enchantment> PHANTOM_HARVEST = key("phantom_harvest");
    public static final ResourceKey<Enchantment> REPULSIVE_SHRIEK = key("repulsive_shriek");
    public static final ResourceKey<Enchantment> GRAVITIDE = key("gravitide");

    /** Level of the enchantment on the stack, or 0 if it is absent or the registries are not available. */
    public static int getLevel(@Nullable HolderLookup.Provider registries, ResourceKey<Enchantment> enchantment, ItemStack stack) {
        if (registries == null) {
            return 0;
        }
        return registries.lookup(Registries.ENCHANTMENT)
                .flatMap(lookup -> lookup.get(enchantment))
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                .orElse(0);
    }

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, EnderSteel.id(name));
    }
}
