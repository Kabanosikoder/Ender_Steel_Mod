package net.panther.endersteel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.panther.endersteel.EnderSteel;
import net.panther.endersteel.effect.ModEffects;

public class GazingVoidOverlay implements LayeredDraw.Layer {
    private static final ResourceLocation EYE_TEXTURE = EnderSteel.id("textures/gui/gazing_void.png");

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.hasEffect(ModEffects.GAZING_VOID)) {
            return;
        }

        int width = guiGraphics.guiWidth();
        int height = guiGraphics.guiHeight();
        int size = Math.min(width, height) / 2;

        // Save current transformation
        PoseStack pose = guiGraphics.pose();
        pose.pushPose();

        // Pulsing
        float time = player.tickCount + deltaTracker.getGameTimeDeltaPartialTick(false);
        float pulse = (float) Math.sin(time * 0.3f) * 0.15f + 1f;
        pose.translate(width / 2f, height / 2f, 0);
        pose.scale(pulse, pulse, 1f);

        // Draw Eye
        guiGraphics.blit(EYE_TEXTURE, -size / 2, -size / 2, 0, 0, size, size, size, size);

        pose.popPose();
    }
}
