package dev.stashy.extrasounds.mc1_20_2.mixin.effect;

import dev.stashy.extrasounds.logics.impl.EntitySoundHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * For player's effect add/remove sound.
 */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin extends ExtendLivingEntityMixin {
    @Unique
    private final EntitySoundHandler soundHandler = new EntitySoundHandler();

    @Override
    protected void extrasounds$invokeAddStatusEffect_OnApplied(StatusEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        super.extrasounds$invokeAddStatusEffect_OnApplied(effect, source, cir);
        if (!effect.shouldShowIcon() || effect.isDurationBelow(1)) {
            return;
        }
        this.soundHandler.onEffectChanged(effect.getEffectType(), EntitySoundHandler.EffectType.ADD);
    }

    @Inject(method = "removeStatusEffectInternal", at = @At("HEAD"))
    private void extrasounds$effectRemoved(StatusEffect statusEffect, CallbackInfoReturnable<StatusEffectInstance> cir) {
        StatusEffectInstance effect = getActiveStatusEffects().get(statusEffect);
        if (effect == null || !effect.shouldShowIcon()) {
            return;
        }
        this.soundHandler.onEffectChanged(effect.getEffectType(), EntitySoundHandler.EffectType.REMOVE);
    }
}
