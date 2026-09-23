package dev.stashy.extrasounds.logics.mixin.resource;

import dev.stashy.extrasounds.logics.entry.SoundPackLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleLogin", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;)V", shift = At.Shift.AFTER))
    private void extrasounds$initPacks(CallbackInfo ci) {
        SoundPackLoader.init().thenRunAsync(() -> {
            Minecraft.getInstance().reloadResourcePacks().thenRunAsync(SoundPackLoader::checkSoundPlayable);
        });
    }
}
