package dev.stashy.extrasounds.logics.impl;

import dev.stashy.extrasounds.logics.ExtraSounds;
import dev.stashy.extrasounds.logics.debug.DebugUtils;
import dev.stashy.extrasounds.logics.runtime.VersionedSoundEventWrapper;
import dev.stashy.extrasounds.sounds.SoundType;
import dev.stashy.extrasounds.sounds.Sounds;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Helper class for managing {@link net.minecraft.world.entity.Entity} status.
 */
public final class EntitySoundHandler {
    public enum EffectType {
        ADD,
        REMOVE,
    }

    public void onEffectChanged(MobEffect effect, EffectType type) {
        if (DebugUtils.DEBUG) {
            ExtraSounds.LOGGER.info("EffectType = {}, Effect = {}", type, effect.getDisplayName().getString());
        }

        final VersionedSoundEventWrapper sound;
        if (type == EffectType.ADD) {
            sound = switch (effect.getCategory()) {
                case HARMFUL -> Sounds.EFFECT_ADD_NEGATIVE;
                case NEUTRAL, BENEFICIAL -> Sounds.EFFECT_ADD_POSITIVE;
            };
        } else if (type == EffectType.REMOVE) {
            sound = switch (effect.getCategory()) {
                case HARMFUL -> Sounds.EFFECT_REMOVE_NEGATIVE;
                case NEUTRAL, BENEFICIAL -> Sounds.EFFECT_REMOVE_POSITIVE;
            };
        } else {
            ExtraSounds.LOGGER.error("Argument of type '{}' is not supported for '{}'", EffectType.class.getSimpleName(), type);
            return;
        }

        ExtraSounds.MANAGER.playSoundUI(sound, SoundType.EFFECTS);
    }

    public void onDeath(Entity entity, BlockPos blockPos) {
        final float flu = (float) ((Math.random() - 0.5f) * 0.333333f);
        final float pitch = flu + (float) Mth.clampedLerp(Math.sqrt(entity.getBbHeight() * entity.getBbWidth()) * 0.4f, 2f, 0.65f);
        ExtraSounds.MANAGER.playSound(Sounds.Entities.POOF, SoundType.ENTITY.category, .7f, pitch, blockPos);
    }

    public void onItemUse(ItemStack item) {
        if (item.getItem() == Items.AIR) {
            return;
        }

        ExtraSounds.MANAGER.playSoundUI(ExtraSounds.MANAGER.getSoundByItem(item, SoundType.DEFAULT_UI), SoundType.ENTITY);
    }
}
