package ie.orangep.audiolib.mixin.client;

import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(SoundManager.class)
public interface SoundManagerSoundsAccessor {
    @Accessor("sounds")
    Map<Identifier, WeightedSoundSet> audiolib$getSounds();
}
