package ie.orangep.audiolib;

import ie.orangep.audiolib.audio.ExternalAudioLibrary;
import ie.orangep.audiolib.item.AudioLibItems;
import ie.orangep.audiolib.network.AudioLibJukeboxNetworking;
import net.fabricmc.api.ModInitializer;

public class Audiolib implements ModInitializer {

    @Override
    public void onInitialize() {
        ExternalAudioLibrary.load();
        AudioLibJukeboxNetworking.registerPayloads();
        AudioLibItems.register();
    }
}
