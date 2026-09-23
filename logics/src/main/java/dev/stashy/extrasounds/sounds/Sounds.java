package dev.stashy.extrasounds.sounds;

import dev.stashy.extrasounds.logics.ExtraSounds;
import dev.stashy.extrasounds.logics.runtime.VersionedSoundEventWrapper;
import dev.stashy.extrasounds.logics.runtime.VersionedSoundWrapper;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundEventRegistration;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Sounds {
    private Sounds() {
    }

    public static final VersionedSoundEventWrapper MUTED = ExtraSounds.createEvent("muted");
    public static final VersionedSoundEventWrapper CHAT = ExtraSounds.createEvent("chat.message");
    public static final VersionedSoundEventWrapper CHAT_MENTION = ExtraSounds.createEvent("chat.mention");
    public static final VersionedSoundEventWrapper HOTBAR_SCROLL = ExtraSounds.createEvent("hotbar_scroll");
    public static final VersionedSoundEventWrapper INVENTORY_OPEN = ExtraSounds.createEvent("inventory.open");
    public static final VersionedSoundEventWrapper INVENTORY_CLOSE = ExtraSounds.createEvent("inventory.close");
    public static final VersionedSoundEventWrapper SCREEN_SCROLL = ExtraSounds.createEvent("generic.scroll");
    public static final VersionedSoundEventWrapper ITEM_DROP = ExtraSounds.createEvent("item.drop");
    public static final VersionedSoundEventWrapper ITEM_PICK = ExtraSounds.createEvent("item.pickup");
    public static final VersionedSoundEventWrapper ITEM_PICK_ALL = ExtraSounds.createEvent("item.pickup_all");
    public static final VersionedSoundEventWrapper ITEM_CLONE = ExtraSounds.createEvent("item.clone");
    public static final VersionedSoundEventWrapper ITEM_DELETE_ALL = ExtraSounds.createEvent("item.delete_all");
    public static final VersionedSoundEventWrapper ITEM_DELETE_PARTIAL = ExtraSounds.createEvent("item.delete_partial");
    public static final VersionedSoundEventWrapper ITEM_DRAG = ExtraSounds.createEvent("item.drag");
    public static final VersionedSoundEventWrapper EFFECT_ADD_POSITIVE = ExtraSounds.createEvent("effect.add.positive");
    public static final VersionedSoundEventWrapper EFFECT_ADD_NEGATIVE = ExtraSounds.createEvent("effect.add.negative");
    public static final VersionedSoundEventWrapper EFFECT_REMOVE_POSITIVE = ExtraSounds.createEvent("effect.remove.positive");
    public static final VersionedSoundEventWrapper EFFECT_REMOVE_NEGATIVE = ExtraSounds.createEvent("effect.remove.negative");
    public static final VersionedSoundEventWrapper KEYBOARD_TYPE = ExtraSounds.createEvent("keyboard.type");
    public static final VersionedSoundEventWrapper KEYBOARD_MOVE = ExtraSounds.createEvent("keyboard.move");
    public static final VersionedSoundEventWrapper KEYBOARD_ERASE = ExtraSounds.createEvent("keyboard.erase");
    public static final VersionedSoundEventWrapper KEYBOARD_CUT = ExtraSounds.createEvent("keyboard.cut");
    public static final VersionedSoundEventWrapper KEYBOARD_PASTE = ExtraSounds.createEvent("keyboard.paste");
    public static final VersionedSoundEventWrapper SCREENSHOT = ExtraSounds.createEvent("keyboard.screenshot");

    public static final class Actions {
        private Actions() {
        }

        public static final VersionedSoundEventWrapper BOW_PULL = ExtraSounds.createEvent("action.bow");
        public static final VersionedSoundEventWrapper SHIELD_BLOCK_START = ExtraSounds.createEvent("action.shield_block.start");
        public static final VersionedSoundEventWrapper SHIELD_BLOCK_STOP = ExtraSounds.createEvent("action.shield_block.stop");
        public static final VersionedSoundEventWrapper REPEATER_ADD = ExtraSounds.createEvent("action.repeater.add");
        public static final VersionedSoundEventWrapper REPEATER_RESET = ExtraSounds.createEvent("action.repeater.reset");
        public static final VersionedSoundEventWrapper REDSTONE_COMPONENT_ON = ExtraSounds.createEvent("action.redstone_component.on");
        public static final VersionedSoundEventWrapper REDSTONE_COMPONENT_OFF = ExtraSounds.createEvent("action.redstone_component.off");
        public static final VersionedSoundEventWrapper REDSTONE_WIRE_CHANGE = ExtraSounds.createEvent("action.redstone_wire.change");
        public static final VersionedSoundEventWrapper JUKEBOX_EJECT = ExtraSounds.createEvent("action.jukebox.eject");
        public static final VersionedSoundEventWrapper CAKE_BITE = ExtraSounds.createEvent("action.cake.bite");
    }

    public static final class Entities {
        private Entities() {
        }

        public static final VersionedSoundEventWrapper POOF = ExtraSounds.createEvent("entity.poof");
    }

    public static SoundEventRegistration aliased(VersionedSoundEventWrapper e) {
        return aliased(e, 1f);
    }

    public static SoundEventRegistration aliased(VersionedSoundEventWrapper e, float volume) {
        return single(e.getId(), volume, 1f, Sound.Type.SOUND_EVENT);
    }

    public static SoundEventRegistration event(Identifier id) {
        return event(id, 0.6f);
    }

    public static SoundEventRegistration event(Identifier id, float volume) {
        return single(id, volume, 1.7f, Sound.Type.SOUND_EVENT);
    }

    public static SoundEventRegistration single(Identifier id, float volume, float pitch, Sound.Type type) {
        return create(new Identifier[]{id}, volume, pitch, type);
    }

    public static SoundEventRegistration create(Identifier[] ids, float volume, float pitch, Sound.Type type) {
        List<Sound> soundList = new ArrayList<>();
        for (Identifier id : ids) {
            if (id != null) {
                Sound instance = (Sound) Objects.requireNonNull(
                        VersionedSoundWrapper.newInstance(id, volume, pitch, 1,
                                type, false, false, 16)
                );
                soundList.add(instance);
            }
        }
        return new SoundEventRegistration(soundList, false, null);
    }
}
