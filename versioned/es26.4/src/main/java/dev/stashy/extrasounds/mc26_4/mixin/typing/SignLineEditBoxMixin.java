package dev.stashy.extrasounds.mc26_4.mixin.typing;

import dev.stashy.extrasounds.logics.impl.TextFieldHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen$SignLineEditBox")
public abstract class SignLineEditBoxMixin {
    @Unique
    private final TextFieldHandler soundHandler = new TextFieldHandler();

    @Inject(method = "setFocused", at = @At("HEAD"))
    private void extrasounds$changeRow(boolean focused, CallbackInfo ci) {
        if (focused) {
            this.soundHandler.onKey(TextFieldHandler.KeyType.CURSOR);
        }
    }
}
