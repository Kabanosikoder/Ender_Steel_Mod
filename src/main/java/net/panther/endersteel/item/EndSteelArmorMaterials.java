package net.panther.endersteel.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.panther.endersteel.EnderSteel;

import java.util.List;
import java.util.Map;

public class EndSteelArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, EnderSteel.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ENDER_STEEL_ARMOR_MATERIAL =
            ARMOR_MATERIALS.register("ender_steel", () -> new ArmorMaterial(
                    Map.of(
                            ArmorItem.Type.BOOTS, 4,
                            ArmorItem.Type.LEGGINGS, 7,
                            ArmorItem.Type.CHESTPLATE, 9,
                            ArmorItem.Type.HELMET, 4,
                            ArmorItem.Type.BODY, 4),
                    20,
                    SoundEvents.ARMOR_EQUIP_NETHERITE,
                    () -> Ingredient.of(ModItems.ENDER_STEEL_INGOT),
                    List.of(new ArmorMaterial.Layer(EnderSteel.id("ender_steel"))),
                    1.5f,
                    0.1f));
}
