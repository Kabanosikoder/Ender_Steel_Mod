package net.panther.endersteel.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Written to {@code endersteel-common.toml}. Values can only be read once the config has loaded. */
public class ModConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // Armor
    public static final ModConfigSpec.DoubleValue EVASION_CHANCE;
    public static final ModConfigSpec.IntValue MAX_EVASION_CHARGES;
    public static final ModConfigSpec.IntValue EVASION_COOLDOWN_SECONDS;

    // Enchantments
    public static final ModConfigSpec.IntValue PHANTOM_HARVEST_HEAL_AMOUNT;
    public static final ModConfigSpec.DoubleValue REPULSIVE_SHRIEK_DAMAGE_REFLECTION;
    public static final ModConfigSpec.DoubleValue REPULSIVE_SHRIEK_KNOCKBACK;

    static {
        BUILDER.push("armor");
        EVASION_CHANCE = BUILDER
                .comment("Chance to evade an attack")
                .defineInRange("evasion_chance", 0.45, 0.0, 1.0);
        MAX_EVASION_CHARGES = BUILDER
                .comment("Maximum number of evasion charges")
                .defineInRange("max_evasion_charges", 5, 0, Integer.MAX_VALUE);
        EVASION_COOLDOWN_SECONDS = BUILDER
                .comment("Time in seconds to restore all charges")
                .defineInRange("evasion_cooldown_seconds", 120, 0, Integer.MAX_VALUE / 20);
        BUILDER.pop();

        BUILDER.push("enchantments");
        PHANTOM_HARVEST_HEAL_AMOUNT = BUILDER
                .comment("Health restored by Phantom Harvest, in half hearts")
                .defineInRange("phantom_harvest_heal_amount", 4, 0, Integer.MAX_VALUE);
        REPULSIVE_SHRIEK_DAMAGE_REFLECTION = BUILDER
                .comment("Portion of damage reflected by Repulsive Shriek")
                .defineInRange("repulsive_shriek_damage_reflection", 0.5, 0.0, 1.0);
        REPULSIVE_SHRIEK_KNOCKBACK = BUILDER
                .comment("Knockback strength of Repulsive Shriek")
                .defineInRange("repulsive_shriek_knockback", 2.0, 0.0, Double.MAX_VALUE);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();
}
