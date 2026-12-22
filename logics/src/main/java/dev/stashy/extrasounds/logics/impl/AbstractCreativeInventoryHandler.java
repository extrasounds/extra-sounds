package dev.stashy.extrasounds.logics.impl;

import dev.stashy.extrasounds.logics.ExtraSounds;
import dev.stashy.extrasounds.logics.impl.state.InventoryClickState;
import dev.stashy.extrasounds.logics.impl.state.InventoryTabType;
import dev.stashy.extrasounds.logics.impl.state.SlotActionType;
import dev.stashy.extrasounds.sounds.SoundType;
import dev.stashy.extrasounds.sounds.Sounds;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractCreativeInventoryHandler {

    protected abstract InventoryTabType getTabType();

    protected abstract @Nullable Slot getActiveSlot();

    public abstract void setActiveSlot(@Nullable Object slot);

    protected abstract @Nullable Slot getDeleteItemSlot();

    protected abstract boolean isCreativeSlot();

    public void onClick(Player player, int slotId, int button, SlotActionType actionType, ItemStack cursor) {
        final Slot slot = this.getActiveSlot();
        final boolean bCreativeSlot = slot != null && this.isCreativeSlot();
        final boolean bMatchDeleteSlot = slot != null && slot == this.getDeleteItemSlot();
        final InventoryClickState state = new InventoryClickState(slot, slotId, cursor, actionType, button, this.getTabType());
        final boolean bOnCreativeTab = state.isOnCreativeTab();

        if (player == null || player.isSpectator()) {
            return;
        }

        // <editor-fold desc="Exception Procedures on Creative Inventory Screen">

        if (actionType == SlotActionType.THROW) {
            // When CreativeInventory is opened, items can be dropped from any slots even if an item being held on cursor.
            final ItemStack slotStack = state.getSlotStack();
            if (button == 0) {
                slotStack.setCount(1);
            } else if (button == 1 && bCreativeSlot) {
                // With holding the Ctrl key; (slotActionType == THROW && button == 1)
                slotStack.setCount(slotStack.getMaxStackSize());
            }
            ExtraSounds.MANAGER.playThrow(slotStack);
            return;
        }

        if (actionType == SlotActionType.QUICK_MOVE) {
            // With holding the Shift key; (slotActionType == QUICK_MOVE)
            if (bOnCreativeTab && !bCreativeSlot && !state.getSlotStack().isEmpty()) {
                // Quick move from Hotbar to Creative slots; stack will be deleted.
                ExtraSounds.MANAGER.playSoundUI(Sounds.ITEM_DELETE_PARTIAL, SoundType.DEFAULT_UI);
                return;
            }
            if (bMatchDeleteSlot) {
                // Shift + Click on deleteItemSlot; clearing Inventory.
                ExtraSounds.MANAGER.playSoundUI(Sounds.ITEM_DELETE_ALL, SoundType.DEFAULT_UI);
                return;
            }
        }

        if (!state.cursorStack.isEmpty()) {
            if (bMatchDeleteSlot) {
                // Clicked deleteItemSlot.
                ExtraSounds.MANAGER.playSoundUI(Sounds.ITEM_DELETE_PARTIAL, SoundType.DEFAULT_UI);
                return;
            }

            if (state.isEmptySpaceClicked() && !bOnCreativeTab) {
                // On Inventory tab, entire stack will be thrown regardless of mouse buttons.
                ExtraSounds.MANAGER.playThrow(state.cursorStack);
                return;
            }

            if (bOnCreativeTab && bCreativeSlot) {
                if (ExtraSounds.MAIN.canItemsCombine(state.getSlotStack(), state.cursorStack) && !state.isRMB) {
                    // Left Mouse Clicked on the same slot in CreativeInventory tab except Hotbar.
                    ExtraSounds.MANAGER.playSoundUI(state.cursorStack, SoundType.GRAB);
                    return;
                } else if (slotId >= 0 && actionType != SlotActionType.CLONE) {
                    // Clicking on another slot will delete or decrement the cursor stack.
                    ExtraSounds.MANAGER.playSoundUI(Sounds.ITEM_DELETE_PARTIAL, SoundType.DEFAULT_UI);
                    return;
                }
            }
        }

        // </editor-fold>

        ExtraSounds.MANAGER.handleInventorySlot(player, state);
    }
}
