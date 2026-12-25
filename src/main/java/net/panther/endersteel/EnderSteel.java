package net.panther.endersteel;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.NeoForge;
import net.panther.endersteel.block.ModBlocks;
import net.panther.endersteel.block.custom.EnderSteelStareBlock;
import net.panther.endersteel.component.EnderSteelDataComponents;
import net.panther.endersteel.config.ModConfig;
import net.panther.endersteel.effect.ModEffects;
import net.panther.endersteel.enchantment.ModEnchantmentEffects;
import net.panther.endersteel.event.EnderSteelArmorEvents;
import net.panther.endersteel.event.VoidMaceEvents;
import net.panther.endersteel.item.EndSteelArmorMaterials;
import net.panther.endersteel.item.ModItemGroup;
import net.panther.endersteel.item.ModItems;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(EnderSteel.MOD_ID)
public class EnderSteel {
    public static final String MOD_ID = "endersteel";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public EnderSteel(IEventBus modEventBus, ModContainer modContainer) {
        EnderSteelDataComponents.COMPONENTS.register(modEventBus);
        EndSteelArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        ModEnchantmentEffects.ENTITY_EFFECTS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModItemGroup.TABS.register(modEventBus);

        modContainer.registerConfig(Type.COMMON, ModConfig.SPEC);

        EnderSteelArmorEvents.register(NeoForge.EVENT_BUS);
        VoidMaceEvents.register(NeoForge.EVENT_BUS);
        EnderSteelStareBlock.LookAtBlockHandler.register(NeoForge.EVENT_BUS);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
