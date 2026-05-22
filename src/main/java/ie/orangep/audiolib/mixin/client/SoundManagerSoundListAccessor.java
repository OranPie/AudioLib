package ie.orangep.audiolib.mixin.client;

import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

    @Mixin(targets = "net.minecraft.client.sound.SoundManager$SoundList")
public interface SoundManagerSoundListAccessor {
    @Accessor("loadedSounds")
    Map<Identifier, WeightedSoundSet> audiolib$getLoadedSounds();
}
