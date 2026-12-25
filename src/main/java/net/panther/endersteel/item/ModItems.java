package net.panther.endersteel.item;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.panther.endersteel.EnderSteel;
import net.panther.endersteel.block.ModBlocks;
import net.panther.endersteel.item.custom.BagelItem;
import net.panther.endersteel.item.custom.EnderSteelArmorItem;
import net.panther.endersteel.item.custom.EnderSteelScytheItem;
import net.panther.endersteel.item.custom.EnderSteelSwordItem;
import net.panther.endersteel.item.custom.VoidMaceItem;

import java.util.List;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EnderSteel.MOD_ID);

    private static final int ARMOR_DURABILITY_FACTOR = 37;

    public static final DeferredItem<Item> ENDER_SCRAP = ITEMS.registerSimpleItem("ender_scrap");
    public static final DeferredItem<Item> ENDER_STEEL_INGOT = ITEMS.registerSimpleItem("ender_steel_ingot");
    public static final DeferredItem<SmithingTemplateItem> ENDER_STEEL_UPGRADE_SMITHING_TEMPLATE =
            ITEMS.register("ender_steel_upgrade_smithing_template", () -> new SmithingTemplateItem(
                    templateText("applies_to"),
                    templateText("ingredients"),
                    templateText("title"),
                    templateText("base_slot_description"),
                    templateText("additions_slot_description"),
                    List.of(
                            ResourceLocation.withDefaultNamespace("item/empty_slot_sword"),
                            ResourceLocation.withDefaultNamespace("item/empty_slot_pickaxe"),
                            ResourceLocation.withDefaultNamespace("item/empty_slot_axe"),
                            ResourceLocation.withDefaultNamespace("item/empty_slot_shovel"),
                            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_helmet"),
                            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate"),
                            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_leggings"),
                            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_boots")),
                    List.of(ResourceLocation.withDefaultNamespace("item/empty_slot_ingot"))));

    // Tools
    public static final DeferredItem<EnderSteelSwordItem> ENDER_STEEL_SWORD = ITEMS.registerItem("ender_steel_sword",
            properties -> new EnderSteelSwordItem(EndSteelToolMaterial.ENDER_STEEL, properties
                    .attributes(SwordItem.createAttributes(EndSteelToolMaterial.ENDER_STEEL, 3, -2.5f))));
    public static final DeferredItem<PickaxeItem> ENDER_STEEL_PICKAXE = ITEMS.registerItem("ender_steel_pickaxe",
            properties -> new PickaxeItem(EndSteelToolMaterial.ENDER_STEEL, properties
                    .attributes(PickaxeItem.createAttributes(EndSteelToolMaterial.ENDER_STEEL, -1, -2.8f))));
    public static final DeferredItem<AxeItem> ENDER_STEEL_AXE = ITEMS.registerItem("ender_steel_axe",
            properties -> new AxeItem(EndSteelToolMaterial.ENDER_STEEL, properties
                    .attributes(AxeItem.createAttributes(EndSteelToolMaterial.ENDER_STEEL, 8, -3.2f))));
    public static final DeferredItem<EnderSteelScytheItem> ENDER_STEEL_SCYTHE = ITEMS.registerItem("ender_steel_scythe",
            properties -> new EnderSteelScytheItem(EndSteelToolMaterial.ENDER_STEEL, properties
                    .attributes(SwordItem.createAttributes(EndSteelToolMaterial.ENDER_STEEL, 6, -2.75f))));
    public static final DeferredItem<ShovelItem> ENDER_STEEL_SHOVEL = ITEMS.registerItem("ender_steel_shovel",
            properties -> new ShovelItem(EndSteelToolMaterial.ENDER_STEEL, properties
                    .attributes(ShovelItem.createAttributes(EndSteelToolMaterial.ENDER_STEEL, 0.5f, -2.8f))));
    public static final DeferredItem<VoidMaceItem> VOID_MACE = ITEMS.registerItem("void_mace",
            properties -> new VoidMaceItem(EndSteelToolMaterial.ENDER_STEEL, properties.durability(1500)));

    // Armor
    public static final DeferredItem<EnderSteelArmorItem> ENDER_STEEL_HELMET =
            registerArmor("ender_steel_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<EnderSteelArmorItem> ENDER_STEEL_CHESTPLATE =
            registerArmor("ender_steel_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<EnderSteelArmorItem> ENDER_STEEL_LEGGINGS =
            registerArmor("ender_steel_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<EnderSteelArmorItem> ENDER_STEEL_BOOTS =
            registerArmor("ender_steel_boots", ArmorItem.Type.BOOTS);

    // Food
    public static final DeferredItem<BagelItem> BAGEL = ITEMS.registerItem("bagel", BagelItem::new);

    // Block items
    public static final DeferredItem<BlockItem> ENDER_STEEL_BLOCK =
            ITEMS.registerSimpleBlockItem(ModBlocks.ENDER_STEEL_BLOCK);
    public static final DeferredItem<BlockItem> ENDER_REMNANT =
            ITEMS.registerSimpleBlockItem(ModBlocks.ENDER_REMNANT);

    private static DeferredItem<EnderSteelArmorItem> registerArmor(String name, ArmorItem.Type type) {
        return ITEMS.registerItem(name, properties -> new EnderSteelArmorItem(
                EndSteelArmorMaterials.ENDER_STEEL_ARMOR_MATERIAL, type,
                properties.durability(type.getDurability(ARMOR_DURABILITY_FACTOR))));
    }

    private static Component templateText(String key) {
        return Component.translatable("item.endersteel.smithing_template.ender_steel_upgrade." + key);
    }
}
