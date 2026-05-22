package ie.orangep.audiolib.client;

import ie.orangep.audiolib.client.model.ExternalAudioDiscModelProvider;
import net.fabricmc.api.ClientModInitializer;

public class AudiolibClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ExternalAudioDiscModelProvider.register();
        AudioLibJukeboxClient.register();
    }
}
