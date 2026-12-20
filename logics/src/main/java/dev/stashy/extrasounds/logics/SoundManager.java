package dev.stashy.extrasounds.logics;

import dev.stashy.extrasounds.logics.debug.DebugUtils;
import dev.stashy.extrasounds.logics.entry.SoundPackLoader;
import dev.stashy.extrasounds.logics.impl.VersionedHotbarSoundHandler;
import dev.stashy.extrasounds.logics.impl.state.InventoryClickState;
import dev.stashy.extrasounds.logics.impl.state.SlotActionTypeImpl;
import dev.stashy.extrasounds.logics.runtime.VersionedPositionedSoundInstanceWrapper;
import dev.stashy.extrasounds.logics.runtime.VersionedSoundEventWrapper;
import dev.stashy.extrasounds.sounds.SoundType;
import dev.stashy.extrasounds.sounds.Sounds;
import me.lonefelidae16.groominglib.api.PrefixableMessageFactory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class SoundManager {
    private static final Logger LOGGER = LogManager.getLogger(
            SoundManager.class,
            new PrefixableMessageFactory(
                    String.format("%s/%s",
                            ExtraSounds.class.getSimpleName(),
                            SoundManager.class.getSimpleName()
                    )
            )
    );

    public static final VersionedSoundEventWrapper FALLBACK_SOUND_EVENT = Sounds.ITEM_PICK;

    private final VersionedHotbarSoundHandler hotbarSoundHandler;
    private final Set<Identifier> missingSoundId;
    private long lastPlayed;
    private Item quickMovingItem;

    public SoundManager() {
        this.hotbarSoundHandler = VersionedHotbarSoundHandler.newInstance();
        this.missingSoundId = new HashSet<>();
        this.lastPlayed = 0;
        this.quickMovingItem = null;
    }

    /**
     * Handles Click and KeyPress on inventory
     *
     * @param player player instance
     * @param state  click state
     */
    public void handleInventorySlot(PlayerEntity player, InventoryClickState state) {
        final SlotActionTypeImpl actionType = state.actionType;

        if (state.isQuickCrafting()) {
            // while dragging.
            return;
        }
        if (state.slotIndex == -1) {
            // screen border clicked.
            return;
        }

        // Determine Slot item.
        final ItemStack slotStack = state.getSlotStack();
        if (actionType == SlotActionTypeImpl.QUICK_MOVE) {
            // cursor holding an item, then Shift + mouse (double) click.
            this.handleQuickMoveSound(slotStack);
            return;
        }
        if (state.isSlotBlocked()) {
            // cannot insert.
            return;
        }

        // Determine Cursor item.
        final ItemStack cursorStack = state.getCursorStack(player);

        final boolean hasCursor = !cursorStack.isEmpty();
        final boolean hasSlot = !slotStack.isEmpty();
        if (!hasCursor && !hasSlot) {
            // Early return when both are empty.
            return;
        }

        if (state.isEmptySpaceClicked()) {
            // Out of screen area.
            if (state.isRMB) {
                cursorStack.setCount(1);
            }
            this.playThrow(cursorStack);
            return;
        }

        // Test if the item should not play sound.
        if (ExtraSounds.MAIN.shouldIgnoreItemSound(cursorStack.getItem(), slotStack.getItem(), state)) {
            return;
        }

        switch (actionType) {
            case PICKUP_ALL:
                if (hasCursor) {
                    this.playSoundUI(Sounds.ITEM_PICK_ALL, SoundType.GRAB);
                }
                break;
            case THROW:
                if (!hasCursor) {
                    if (state.button == 0) {
                        // one item drop from stack (default: Q key)
                        slotStack.setCount(1);
                    }
                    this.playThrow(slotStack);
                }
                break;
            default:
                /*
                 * hasCursor == true, hasSlot == true
                 *  --> ItemStack#canCombine ? PLACE : EXCHANGE;
                 *
                 * hasCursor == true, hasSlot == false
                 *  --> PLACE
                 *
                 * hasCursor == false, hasSlot == true
                 *  --> PICKUP
                 */
                if (!hasSlot || hasCursor && ExtraSounds.MAIN.canItemsCombine(slotStack, cursorStack)) {
                    this.playSoundUI(cursorStack, SoundType.PLACE);
                } else {
                    this.playSoundUI(slotStack, SoundType.GRAB);
                }
        }
    }

    public void hotbar(int i) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) {
            return;
        }

        if (!PlayerInventory.isValidHotbarIndex(i)) {
            LOGGER.error("Invalid index '{}' was passed.", i, new IndexOutOfBoundsException());
            return;
        }

        ItemStack stack = ExtraSounds.MAIN.getPlayerInventory(player).getInvStack(i);
        if (stack.isEmpty()) {
            this.playSoundUI(Sounds.HOTBAR_SCROLL, SoundType.HOTBAR);
        } else {
            this.playSoundUI(stack, SoundType.HOTBAR);
        }
    }

    public void blockInteract(VersionedSoundEventWrapper snd, BlockPos position) {
        SoundType blockIntr = SoundType.BLOCK_INTR;
        this.playSound(snd, blockIntr.category, 1f, blockIntr.pitch, position);
    }

    public void blockInteract(ItemStack itemStack, BlockPos position) {
        this.blockInteract(this.getSoundByStack(itemStack, SoundType.DEFAULT_UI), position);
    }

    public void playSoundUI(VersionedSoundEventWrapper snd, SoundType type) {
        this.playSoundUI(snd, type.category, type.pitch);
    }

    public void playSoundUI(ItemStack itemStack, SoundType type) {
        this.playSoundUI(this.getSoundByStack(itemStack, type), type.category, type.pitch);
    }

    /**
     * SlotActionType.QUICK_MOVE is too many method calls
     *
     * @param itemStack Target item to quickMove
     * @see net.minecraft.client.network.ClientPlayerInteractionManager#clickSlot
     * @see ScreenHandler#internalOnSlotClick
     */
    private void handleQuickMoveSound(ItemStack itemStack) {
        final Item item = itemStack.getItem();
        if (item == Items.AIR) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastPlayed > 10 || item != this.quickMovingItem) {
            this.playSoundUI(itemStack, SoundType.GRAB);
            this.lastPlayed = now;
            this.quickMovingItem = item;
        }
    }

    public void playSoundUI(VersionedSoundEventWrapper snd, SoundCategory category) {
        this.playSoundUI(snd, category, 1);
    }

    public void playSoundUI(VersionedSoundEventWrapper snd, SoundCategory category, float pitch, SoundCategory... optionalVolumes) {
        float volume = 1;
        if (optionalVolumes != null) {
            for (SoundCategory cat : optionalVolumes) {
                volume = Math.min(ExtraSounds.MAIN.getSoundVolume(cat), volume);
            }
        }
        this.playSound(snd, category, volume, pitch, null);
    }

    public void playSound(VersionedSoundEventWrapper snd, SoundCategory category, float volume, float pitch, @Nullable BlockPos position) {
        if (snd == null) {
            SoundManager.LOGGER.error("Passed a null argument of SoundEvent!", new IllegalArgumentException());
            return;
        }

        volume *= ExtraSounds.MAIN.getSoundVolume(Mixers.MASTER);
        if (volume == 0 || this.isMuted(category)) {
            // skip reflection when volume is zero.
            if (DebugUtils.DEBUG) {
                LOGGER.warn("Sound '{}' was suppressed: zero volume.", snd.getId());
            }
            return;
        }
        final VersionedPositionedSoundInstanceWrapper soundInstance;
        if (position == null) {
            soundInstance = VersionedPositionedSoundInstanceWrapper.newInstance(
                    snd.getId(), category, volume, pitch, false, 0, SoundInstance.AttenuationType.NONE,
                    0.0D, 0.0D, 0.0D, true
            );
        } else {
            soundInstance = VersionedPositionedSoundInstanceWrapper.newInstance(
                    snd.getId(), category, volume, pitch, false, 0, SoundInstance.AttenuationType.LINEAR,
                    position.getX() + 0.5, position.getY() + 0.5, position.getZ() + 0.5, false
            );
        }
        this.stopSound(snd, category);
        this.playSound(Objects.requireNonNull(soundInstance));
    }

    public boolean isMuted(SoundType type) {
        return this.isMuted(type.category);
    }

    private boolean isMuted(SoundCategory category) {
        return ExtraSounds.MAIN.getSoundVolume(category) == 0;
    }

    private void playSound(SoundInstance instance) {
        try {
            long now = System.currentTimeMillis();
            if (now - this.lastPlayed > 5) {
                ExtraSounds.MAIN.playSound(instance);
                this.lastPlayed = now;
                if (DebugUtils.DEBUG) {
                    LOGGER.info("Playing sound: {}", instance.getId());
                }
            } else {
                if (DebugUtils.DEBUG) {
                    LOGGER.warn("Sound '{}' was suppressed: fast interval between method calls.", instance.getId());
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to play sound.", e);
        }
    }

    public void playThrow(ItemStack itemStack) {
        this.playThrow(itemStack, Mixers.SCREENS);
    }

    /**
     * Plays the weighted THROW sound.<br>
     * The pitch is clamped between 1.5 - 2.0. The smaller stack, the higher.<br>
     * If an ItemStack is not stackable, the pitch is maximum.
     *
     * @param itemStack Target stack to adjust the pitch.
     * @param category  {@link SoundCategory} to adjust the volume.
     * @see MathHelper#lerp
     * @see net.minecraft.client.sound.SoundSystem#play
     * @see net.minecraft.client.sound.SoundSystem#getAdjustedPitch
     */
    public void playThrow(ItemStack itemStack, SoundCategory category) {
        if (itemStack.isEmpty()) {
            return;
        }
        final float maxPitch = 2f;
        final float pitch = (!itemStack.isStackable()) ? maxPitch :
                MathHelper.lerp((itemStack.getCount() - 1f) / (itemStack.getItem().getMaxCount() - 1f), maxPitch, 1.5f);
        this.playSoundUI(Sounds.ITEM_DROP, category, pitch, Mixers.ITEM_DROP);
    }

    public void stopSound(VersionedSoundEventWrapper e, SoundCategory category) {
        MinecraftClient.getInstance().getSoundManager().stopSounds(e.getId(), category);
    }


    public VersionedSoundEventWrapper getSoundByStack(ItemStack item, SoundType type) {
        final Identifier itemModelId = ExtraSounds.getClickId(ExtraSounds.MAIN.getItemIdWithComponents(item), type);
        final Identifier itemId = ExtraSounds.getClickId(ExtraSounds.MAIN.getItemId(item.getItem()), type);
        final Optional<VersionedSoundEventWrapper> sound = SoundPackLoader.getSoundEventById(itemModelId, itemId);
        if (sound.isPresent()) {
            return sound.get();
        } else {
            logMissingSoundId(itemId);
            if (!itemModelId.equals(itemId)) {
                logMissingSoundId(itemModelId);
            }
            return FALLBACK_SOUND_EVENT;
        }
    }

    private void logMissingSoundId(Identifier id) {
        if (this.missingSoundId.add(id)) {
            LOGGER.error("Sound '{}' cannot be found in packs.", id);
        }
    }

    public VersionedHotbarSoundHandler getHotbarSoundHandler() {
        return this.hotbarSoundHandler;
    }
}
