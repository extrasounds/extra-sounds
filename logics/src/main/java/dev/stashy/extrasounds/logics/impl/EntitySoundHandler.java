package dev.stashy.extrasounds.logics.impl;

import dev.stashy.extrasounds.logics.ExtraSounds;
import dev.stashy.extrasounds.logics.debug.DebugUtils;
import dev.stashy.extrasounds.logics.runtime.VersionedSoundEventWrapper;
import dev.stashy.extrasounds.logics.runtime.VersionedText;
import dev.stashy.extrasounds.sounds.SoundType;
import dev.stashy.extrasounds.sounds.Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import java.util.HashSet;
import java.util.Set;

/**
 * Helper class for managing {@link net.minecraft.entity.Entity} status.
 */
public final class EntitySoundHandler {
    public enum EffectType {
        ADD,
        REMOVE,
    }

    private final Set<StatusEffect> statusEffects = new HashSet<>();

    public void onEffectChanged(StatusEffect effect, EffectType type) {
        if (DebugUtils.DEBUG) {
            ExtraSounds.LOGGER.info("EffectType = {}, Effect = {}", type, VersionedText.newInstance(effect.method_5560()).asString());
        }

        final VersionedSoundEventWrapper sound;
        if (type == EffectType.ADD) {
            this.statusEffects.add(effect);
            switch (effect.getType()) {
                case HARMFUL:
                    sound = Sounds.EFFECT_ADD_NEGATIVE;
                    break;
                case NEUTRAL:
                case BENEFICIAL:
                default:
                    sound = Sounds.EFFECT_ADD_POSITIVE;
            }
        } else if (type == EffectType.REMOVE) {
            if (!this.statusEffects.contains(effect)) {
                return;
            }
            this.statusEffects.remove(effect);
            switch (effect.getType()) {
                case HARMFUL:
                    sound = Sounds.EFFECT_REMOVE_NEGATIVE;
                    break;
                case NEUTRAL:
                case BENEFICIAL:
                default:
                    sound = Sounds.EFFECT_REMOVE_POSITIVE;
            }
        } else {
            ExtraSounds.LOGGER.error("Argument of type '{}' is not supported for '{}'", EffectType.class.getSimpleName(), type);
            return;
        }

        ExtraSounds.MANAGER.playSoundUI(sound, SoundType.EFFECTS);
    }

    public void onDeath(Entity entity, BlockPos blockPos) {
        final float flu = (float) ((Math.random() - 0.5f) * 0.333333f);
        final float pitch = flu + (float) MathHelper.clampedLerp(2f, 0.5f, Math.sqrt(entity.getHeight() * entity.getWidth()) * 0.4f);
        ExtraSounds.MANAGER.playSound(Sounds.Entities.POOF, SoundType.ENTITY.category, .7f, pitch, blockPos);
    }

    public void onItemUse(ItemStack itemStack) {
        if (itemStack.getItem() == Items.AIR) {
            return;
        }

        ExtraSounds.MANAGER.playSoundUI(ExtraSounds.MANAGER.getSoundByStack(itemStack, SoundType.GRAB), SoundType.ENTITY);
    }
}
