package ie.orangep.audiolib.client.sound;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.floatprovider.ConstantFloatProvider;

import java.util.Map;

public final class ExternalAudioSoundRegistrar {
    private ExternalAudioSoundRegistrar() {
    }

    public static void add(Map<Identifier, WeightedSoundSet> sounds, ExternalAudioEntry entry) {
        WeightedSoundSet set = new WeightedSoundSet(entry.soundEventId(), null);
        set.add(new Sound(
                entry.soundNameId().toString(),
                ConstantFloatProvider.create(1.0F),
                ConstantFloatProvider.create(1.0F),
                1,
                Sound.RegistrationType.FILE,
                true,
                false,
                16
        ));
        sounds.put(entry.soundEventId(), set);
    }
}
