package dev.stashy.extrasounds.mc1_16_2.mixin.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(LivingEntity.class)
public abstract class ExtendLivingEntityMixin {
    @Shadow
    public abstract Map<StatusEffect, StatusEffectInstance> getActiveStatusEffects();

    @Inject(
            method = "addStatusEffect",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;onStatusEffectApplied(Lnet/minecraft/entity/effect/StatusEffectInstance;)V")
    )
    protected void extrasounds$invokeAddStatusEffect_OnApplied(StatusEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        // Empty body for overrideable injection point
    }
}
