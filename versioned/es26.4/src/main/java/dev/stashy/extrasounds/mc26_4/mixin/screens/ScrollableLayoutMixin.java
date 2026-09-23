package dev.stashy.extrasounds.mc26_4.mixin.screens;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.stashy.extrasounds.logics.impl.ScreenScrollHandler;
import net.minecraft.client.gui.layouts.Layout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * For scrollable screen scroll sound.
 */
@Mixin(targets = "net.minecraft.client.gui.components.ScrollableLayout$Container")
public abstract class ScrollableLayoutMixin {
    @Unique
    private final ScreenScrollHandler soundHandler = new ScreenScrollHandler();

    @WrapOperation(method = "setScrollAmount", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/Layout;setY(I)V"))
    private void extrasounds$loomScreenReset(Layout instance, int offset, Operation<Void> original) {
        original.call(instance, offset);
        this.soundHandler.onScroll(offset / ScreenScrollHandler.SCROLL_THRESHOLD);
    }
}
