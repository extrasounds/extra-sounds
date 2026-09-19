package dev.stashy.extrasounds.mc26_4.mixin.screens;

import dev.stashy.extrasounds.logics.impl.AbstractCreativeInventoryHandler;
import dev.stashy.extrasounds.logics.impl.ScreenScrollHandler;
import dev.stashy.extrasounds.logics.impl.state.InventoryTabType;
import dev.stashy.extrasounds.logics.impl.state.SlotActionType;
import dev.stashy.extrasounds.logics.mixin.access.ItemPickerMenuAccessor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * For Creative screen sound.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
    @Unique
    private static final CreativeModeTab.Type TYPE_INVENTORY = CreativeModeTab.Type.INVENTORY;
    @Unique
    private static final String METHOD_SIGN_SCROLL_ITEMS = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;scrollTo(F)V";

    @Unique
    private final ScreenScrollHandler screenScrollHandler = new ScreenScrollHandler();
    @Unique
    private CreativeModeTab currentTab = selectedTab;
    @Unique
    private final AbstractCreativeInventoryHandler inventoryHandler = new AbstractCreativeInventoryHandler() {
        private SlotWidget activeSlot;

        @Override
        protected InventoryTabType getTabType() {
            if (selectedTab.getType() == TYPE_INVENTORY) {
                return InventoryTabType.INVENTORY;
            } else {
                return InventoryTabType.CREATIVE;
            }
        }

        @Override
        protected @Nullable Slot getActiveSlot() {
            return (this.activeSlot != null) ? this.activeSlot.slot() : null;
        }

        @Override
        public void setActiveSlot(@Nullable Object slot) {
            if (slot instanceof SlotWidget widget) {
                this.activeSlot = widget;
            } else {
                this.activeSlot = null;
            }
        }

        @Override
        protected Slot getDeleteItemSlot() {
            return CreativeModeInventoryScreenMixin.this.destroyItemSlot;
        }

        @Override
        protected boolean isCreativeSlot() {
            return CreativeModeInventoryScreenMixin.this.isCreativeSlot(this.activeSlot);
        }
    };

    @Shadow
    private static CreativeModeTab selectedTab;
    @Shadow
    @Nullable
    private Slot destroyItemSlot;
    @Shadow
    private float scrollOffs;

    @Shadow
    protected abstract boolean isCreativeSlot(SlotWidget slotWidget);

    public CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu screenHandler, Inventory playerInventory, Component text) {
        super(screenHandler, playerInventory, text);
    }

    @Inject(method = "slotClicked", at = @At("HEAD"))
    private void extrasounds$creativeInventoryClickEvent(@Nullable SlotWidget slotWidget, int slotId, int button, ContainerInput input, CallbackInfo ci) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        SlotActionType actionType = switch (input) {
            case PICKUP -> SlotActionType.PICKUP;
            case QUICK_MOVE -> SlotActionType.QUICK_MOVE;
            case SWAP -> SlotActionType.SWAP;
            case THROW -> SlotActionType.THROW;
            case CLONE -> SlotActionType.CLONE;
            case PICKUP_ALL -> SlotActionType.PICKUP_ALL;
            case QUICK_CRAFT -> SlotActionType.QUICK_CRAFT;
        };

        this.inventoryHandler.setActiveSlot(slotWidget);
        this.inventoryHandler.onClick(this.minecraft.player, slotId, button, actionType, this.menu.getCarried());
    }

    @Inject(method = "showTab", at = @At("HEAD"))
    private void extrasounds$tabChange(CreativeModeTab group, CallbackInfo ci) {
        if (this.currentTab != group) {
            this.screenScrollHandler.resetScrollPos();
            this.currentTab = group;
        }
    }

    @Inject(method = "mouseDragged", at = @At(value = "INVOKE", target = METHOD_SIGN_SCROLL_ITEMS))
    private void extrasounds$creativeScreenScrollDrag(CallbackInfoReturnable<Boolean> cir) {
        if (this.getMenu() instanceof ItemPickerMenuAccessor accessor) {
            this.screenScrollHandler.onScroll(accessor.invokeGetRowIndexForScroll(this.scrollOffs));
        }
    }

    @Inject(method = "mouseScrolled", at = @At(value = "INVOKE", target = METHOD_SIGN_SCROLL_ITEMS))
    private void extrasounds$creativeScreenScroll(CallbackInfoReturnable<Boolean> cir) {
        if (this.getMenu() instanceof ItemPickerMenuAccessor accessor) {
            this.screenScrollHandler.onScroll(accessor.invokeGetRowIndexForScroll(this.scrollOffs));
        }
    }

    @Inject(method = "resize(II)V", at = @At(value = "INVOKE", target = METHOD_SIGN_SCROLL_ITEMS))
    private void extrasounds$creativeScreenScrollOnResize(CallbackInfo ci) {
        if (this.getMenu() instanceof ItemPickerMenuAccessor accessor) {
            this.screenScrollHandler.onScroll(accessor.invokeGetRowIndexForScroll(this.scrollOffs));
        }
    }

    @Inject(method = "refreshSearchResults", at = @At("HEAD"))
    private void extrasounds$resetCreativeScrollPos(CallbackInfo ci) {
        this.screenScrollHandler.resetScrollPos();
    }
}
