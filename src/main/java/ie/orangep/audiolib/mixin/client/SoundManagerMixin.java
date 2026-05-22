package ie.orangep.audiolib.mixin.client;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import ie.orangep.audiolib.audio.ExternalAudioLibrary;
import ie.orangep.audiolib.client.sound.ExternalAudioSoundRegistrar;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.resource.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.util.profiler.Profiler;

@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {
    @Inject(method = "apply(Ljava/lang/Object;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V", at = @At("HEAD"))
    private void audiolib$addExternalAudio(Object soundList, ResourceManager resourceManager, Profiler profiler, CallbackInfo ci) {
        SoundManagerSoundListAccessor accessor = (SoundManagerSoundListAccessor) soundList;
        for (ExternalAudioEntry entry : ExternalAudioLibrary.entries()) {
            ExternalAudioSoundRegistrar.add(accessor.audiolib$getLoadedSounds(), entry);
        }
    }
}
