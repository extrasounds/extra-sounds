package dev.stashy.extrasounds.mc26_4.mixin.screens;

import dev.stashy.extrasounds.logics.impl.ScreenScrollHandler;
import dev.stashy.extrasounds.mc26_4.bridge.ScrollableScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * An implementation mixin of {@link ScrollableLayoutMixin}.
 */
@Mixin(Screen.class)
public abstract class ExtendScreenMixin implements ScrollableScreen {
    @Shadow
    @Final
    protected Minecraft minecraft;
    @Unique
    private KeyEvent extrasounds$currentKeyEvent;

    @Inject(method = "keyPressed", at = @At("HEAD"))
    private void extrasounds$storeKeyEvent(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        this.extrasounds$currentKeyEvent = event;
    }

    @Override
    public void extrasounds$onScroll(ScreenScrollHandler handler, int amount) {
        if (this.extrasounds$currentKeyEvent != null) {
            if (this.minecraft.options.keyInventory.matches(this.extrasounds$currentKeyEvent)) {
                // If the inventory key is the same as the key used to change focus between GUI components,
                // the scrolling sound takes precedence, and the screen closing sound does not play.
                // (Example: Tab key, Arrow keys)
                return;
            }
            if (this.extrasounds$currentKeyEvent.isEscape()) {
                return;
            }
        }

        handler.onScroll(amount);
    }
}
