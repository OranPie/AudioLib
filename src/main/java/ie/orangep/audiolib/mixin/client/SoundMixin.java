package ie.orangep.audiolib.mixin.client;

import ie.orangep.audiolib.client.sound.AudioLibSoundPaths;
import net.minecraft.client.sound.Sound;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sound.class)
public abstract class SoundMixin {
    @Shadow
    @Final
    private Identifier id;

    @Inject(method = "getLocation", at = @At("HEAD"), cancellable = true)
    private void audiolib$getLocation(CallbackInfoReturnable<Identifier> cir) {
        if (AudioLibSoundPaths.hasSupportedExtension(id)) {
            cir.setReturnValue(AudioLibSoundPaths.toSoundResource(id));
        }
    }
}
