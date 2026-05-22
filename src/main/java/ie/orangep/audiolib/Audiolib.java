package ie.orangep.audiolib;

import ie.orangep.audiolib.audio.ExternalAudioLibrary;
import ie.orangep.audiolib.item.AudioLibItems;
import net.fabricmc.api.ModInitializer;

public class Audiolib implements ModInitializer {

    @Override
    public void onInitialize() {
        ExternalAudioLibrary.load();
        AudioLibItems.register();
    }
}
