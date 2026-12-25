package net.panther.endersteel.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.panther.endersteel.EnderSteel;

import java.util.function.Supplier;

public enum EndSteelToolMaterial implements Tier {
    ENDER_STEEL(BlockTags.create(EnderSteel.id("incorrect_for_ender_steel_tool")), 2532, 10.45F, 4.5F, 17,
            () -> Ingredient.of(ModItems.ENDER_STEEL_INGOT));

    private final TagKey<Block> incorrectBlocksForDrops;
    private final int uses;
    private final float speed;
    private final float attackDamageBonus;
    private final int enchantmentValue;
    // Lazy: the ingot is not registered yet when this enum is initialized.
    private final Supplier<Ingredient> repairIngredient;

    EndSteelToolMaterial(TagKey<Block> incorrectBlocksForDrops, int uses, float speed, float attackDamageBonus,
                         int enchantmentValue, Supplier<Ingredient> repairIngredient) {
        this.incorrectBlocksForDrops = incorrectBlocksForDrops;
        this.uses = uses;
        this.speed = speed;
        this.attackDamageBonus = attackDamageBonus;
        this.enchantmentValue = enchantmentValue;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getUses() {
        return this.uses;
    }

    @Override
    public float getSpeed() {
        return this.speed;
    }

    @Override
    public float getAttackDamageBonus() {
        return this.attackDamageBonus;
    }

    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return this.incorrectBlocksForDrops;
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }
}
