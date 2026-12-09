package me.mubioh.bedrockcoordinates.client.gui;

import me.mubioh.bedrockcoordinates.config.CoordinateConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

import java.util.Locale;

public class CoordinatesDisplay implements HudElement {

    private static final int TEXT_PADDING_X = 5;
    private static final int TEXT_PADDING_Y = 3;
    private static final int BACKGROUND_COLOR = 0xCC000000; // Restored your original CC alpha
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int XYZ_DECIMALS = 3;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        final Minecraft client = Minecraft.getInstance();
        final Player player = client.player;

        if (player == null || client.gui.hud.isHidden() || client.getDebugOverlay().showDebugScreen()) return;

        final CoordinateConfig config = CoordinateConfig.instance();
        if (!config.showCoordinates()) return;

        String xStr, yStr, zStr;

        if (config.displayMode() == CoordinateConfig.DisplayMode.BLOCK) {
            BlockPos pos = player.blockPosition();
            xStr = Integer.toString(pos.getX());
            yStr = Integer.toString(pos.getY());
            zStr = Integer.toString(pos.getZ());
        } else {
            String fmt = "%." + XYZ_DECIMALS + "f";
            xStr = String.format(Locale.ROOT, fmt, player.getX());
            yStr = String.format(Locale.ROOT, fmt, player.getY());
            zStr = String.format(Locale.ROOT, fmt, player.getZ());
        }

        final Component coordinatesText = Component.translatable("hud.coordinates.position", xStr, yStr, zStr);

        final int textWidth = client.font.width(coordinatesText);
        final int textHeight = client.font.lineHeight;
        final int screenHeight = client.getWindow().getGuiScaledHeight();

        // Match your old positioning logic exactly
        final int xPos = 0;
        final int yPos = screenHeight / 10;

        final int bgLeft = xPos;
        final int bgTop = yPos - TEXT_PADDING_Y;
        final int bgRight = xPos + textWidth + (TEXT_PADDING_X * 2);
        final int bgBottom = yPos + textHeight + TEXT_PADDING_Y;

        // Draw background box at the absolute screen edge (x=0)
        graphics.fill(bgLeft, bgTop, bgRight, bgBottom, BACKGROUND_COLOR);

        // Draw text with the padding offset (x=5)
        graphics.text(client.font, coordinatesText, xPos + TEXT_PADDING_X, yPos, TEXT_COLOR, true);
    }
}