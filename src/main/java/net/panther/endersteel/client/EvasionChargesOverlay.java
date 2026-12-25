package net.panther.endersteel.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.panther.endersteel.EnderSteel;
import net.panther.endersteel.config.ModConfig;
import net.panther.endersteel.item.custom.EnderSteelArmorItem;

public class EvasionChargesOverlay implements LayeredDraw.Layer {
    private static final ResourceLocation CHARGE_EMPTY = EnderSteel.id("textures/gui/ender_steel_armor_empty.png");
    private static final ResourceLocation CHARGE_FULL = EnderSteel.id("textures/gui/ender_steel_armor_full.png");
    private static final int TEXTURE_SIZE = 9;
    private static final int ROW_HEIGHT = 10;

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null || player.isSpectator() || !EnderSteelArmorItem.isWearingFullSet(player)) {
            return;
        }

        int charges = EnderSteelArmorItem.getCharges(player.getItemBySlot(EquipmentSlot.CHEST));
        int x = guiGraphics.guiWidth() / 2 - 91; // Same alignment as vanilla bars
        // leftHeight is where the next bar on the left goes: above the armor bar, however many heart rows there are
        int y = guiGraphics.guiHeight() - minecraft.gui.leftHeight;

        for (int i = 0; i < ModConfig.MAX_EVASION_CHARGES.get(); i++) {
            guiGraphics.blit(i < charges ? CHARGE_FULL : CHARGE_EMPTY,
                    x + i * (TEXTURE_SIZE + 1), y, 0, 0,
                    TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
        }
        minecraft.gui.leftHeight += ROW_HEIGHT;
    }
}
