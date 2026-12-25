package net.panther.endersteel.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.panther.endersteel.EnderSteel;

public class ModItemGroup {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EnderSteel.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ENDER_STEEL_GROUP =
            TABS.register("ender_steel_group", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemgroup.ender_steel_group"))
                    .icon(ModItems.ENDER_STEEL_INGOT::toStack)
                    .displayItems((parameters, output) -> {
                        // Resources
                        output.accept(ModItems.ENDER_STEEL_INGOT);
                        output.accept(ModItems.ENDER_SCRAP);
                        output.accept(ModItems.ENDER_STEEL_UPGRADE_SMITHING_TEMPLATE);

                        // Tools and weapons
                        output.accept(ModItems.ENDER_STEEL_SWORD);
                        output.accept(ModItems.ENDER_STEEL_PICKAXE);
                        output.accept(ModItems.ENDER_STEEL_AXE);
                        output.accept(ModItems.ENDER_STEEL_SCYTHE);
                        output.accept(ModItems.ENDER_STEEL_SHOVEL);
                        output.accept(ModItems.VOID_MACE);

                        // Armor
                        output.accept(ModItems.ENDER_STEEL_HELMET);
                        output.accept(ModItems.ENDER_STEEL_CHESTPLATE);
                        output.accept(ModItems.ENDER_STEEL_LEGGINGS);
                        output.accept(ModItems.ENDER_STEEL_BOOTS);

                        // Food
                        output.accept(ModItems.BAGEL); // funny bagel ngl

                        // Blocks
                        output.accept(ModItems.ENDER_STEEL_BLOCK);
                        output.accept(ModItems.ENDER_REMNANT);

                        // Enchanted books, one per level
                        parameters.holders().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                                .filter(enchantment -> enchantment.key().location().getNamespace().equals(EnderSteel.MOD_ID))
                                .forEach(enchantment -> {
                                    for (int level = enchantment.value().getMinLevel(); level <= enchantment.value().getMaxLevel(); level++) {
                                        output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, level)));
                                    }
                                });
                    })
                    .build());
}
