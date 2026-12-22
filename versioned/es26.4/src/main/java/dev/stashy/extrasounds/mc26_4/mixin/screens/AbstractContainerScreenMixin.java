package dev.stashy.extrasounds.mc26_4.mixin.screens;

import com.llamalad7.mixinextras.sugar.Local;
import dev.stashy.extrasounds.logics.ExtraSounds;
import dev.stashy.extrasounds.sounds.SoundType;
import dev.stashy.extrasounds.sounds.Sounds;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

/**
 * For {@link net.minecraft.world.inventory.ContainerInput#QUICK_CRAFT} sound on Inventory.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow
    protected @Final Set<Slot> quickCraftSlots;

    @Inject(method = "mouseDragged(Lnet/minecraft/client/input/MouseButtonEvent;DD)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;recalculateQuickCraftRemaining()V", shift = At.Shift.AFTER))
    private void extrasounds$quickCraftSound(CallbackInfoReturnable<Boolean> cir, @Local SlotWidget slotWidget) {
        if (slotWidget != null && !quickCraftSlots.contains(slotWidget.slot()) && quickCraftSlots.size() > 1) {
            ExtraSounds.MANAGER.playSoundUI(Sounds.ITEM_DRAG, SoundType.PLACE);
        }
    }
}
