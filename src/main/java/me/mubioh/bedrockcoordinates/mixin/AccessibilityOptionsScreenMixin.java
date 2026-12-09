package me.mubioh.bedrockcoordinates.mixin;

import me.mubioh.bedrockcoordinates.config.CoordinateConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

@Mixin(AccessibilityOptionsScreen.class)
public class AccessibilityOptionsScreenMixin {

    @Inject(method = "options", at = @At("RETURN"), cancellable = true)
    private static void injectCoordinatesToggle(Options options, CallbackInfoReturnable<OptionInstance<?>[]> cir) {
        OptionInstance<?>[] original = cir.getReturnValue();

        OptionInstance<Boolean> toggle = OptionInstance.createBoolean(
                "options.bedrockcoordinates.show_coordinates",
                OptionInstance.noTooltip(),
                CoordinateConfig.instance().showCoordinates(),
                value -> {
                    CoordinateConfig.instance().setShowCoordinates(value);
                    CoordinateConfig.save();
                }
        );

        OptionInstance<?>[] withToggle = Arrays.copyOf(original, original.length + 1);
        withToggle[original.length] = toggle;

        cir.setReturnValue(withToggle);
    }
}