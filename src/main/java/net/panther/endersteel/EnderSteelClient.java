package net.panther.endersteel;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.panther.endersteel.client.EvasionChargesOverlay;
import net.panther.endersteel.client.GazingVoidOverlay;

@Mod(value = EnderSteel.MOD_ID, dist = Dist.CLIENT)
public class EnderSteelClient {
    public EnderSteelClient(IEventBus modEventBus) {
        modEventBus.addListener(EnderSteelClient::registerGuiLayers);
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, EnderSteel.id("evasion_charges"), new EvasionChargesOverlay());
        event.registerAboveAll(EnderSteel.id("gazing_void"), new GazingVoidOverlay());
    }
}
