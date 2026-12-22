package dev.stashy.extrasounds.mc26_4.mixin.screens;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.stashy.extrasounds.logics.impl.ScreenScrollHandler;
import dev.stashy.extrasounds.mc26_4.bridge.ScrollableScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.layouts.Layout;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A listener mixin of {@link ExtendScreenMixin} that has a scrollable widget.
 */
@Mixin(targets = "net.minecraft.client.gui.components.ScrollableLayout$Container")
public abstract class ScrollableLayoutMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private ScreenScrollHandler extrasounds$screenScrollHandler;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void extrasounds$initHandler(CallbackInfo ci) {
        this.extrasounds$screenScrollHandler = new ScreenScrollHandler();
    }

    @WrapOperation(method = "setScrollAmount", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/Layout;setY(I)V"))
    private void extrasounds$changeScrollAmount(Layout instance, int offset, Operation<Void> original) {
        original.call(instance, offset);

        if (this.minecraft.gui.screen() instanceof ScrollableScreen scrollableScreen) {
            scrollableScreen.extrasounds$onScroll(this.extrasounds$screenScrollHandler, offset / ScreenScrollHandler.SCROLL_THRESHOLD);
        }
    }
}
