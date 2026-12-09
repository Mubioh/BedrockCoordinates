package me.mubioh.bedrockcoordinates.client;

import me.mubioh.bedrockcoordinates.client.gui.CoordinatesDisplay;
import me.mubioh.bedrockcoordinates.config.CoordinateConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class BedrockCoordinatesClient implements ClientModInitializer {

    public static final String MOD_ID = "bedrockcoordinates";
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(MOD_ID, "display");

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.parse("key.categories.bedrockcoordinates"));

    private static KeyMapping toggleModeKey;

    @Override
    public void onInitializeClient() {
        CoordinateConfig.load();

        HudElementRegistry.addLast(HUD_ID, new CoordinatesDisplay());

        toggleModeKey = KeyMappingHelper.registerKeyMapping(new KeyMapping
                ( "key.bedrockcoordinates.toggle_mode", InputConstants.KEY_B, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleModeKey.consumeClick()) {
                var mode = CoordinateConfig.instance().toggleDisplayMode();
                CoordinateConfig.save();

                if (client.gui.toastManager() != null) {
                    Component title = Component.translatable("bedrockcoordinates.toast.title");
                    Component description = Component.translatable(
                            "bedrockcoordinates.mode_switched",
                            Component.translatable(mode == CoordinateConfig.DisplayMode.BLOCK
                                    ? "bedrockcoordinates.mode.block"
                                    : "bedrockcoordinates.mode.xyz")
                    );

                    client.gui.toastManager().addToast(
                            new SystemToast(
                                    SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                                    title,
                                    description
                            )
                    );
                }
            }
        });
    }
}