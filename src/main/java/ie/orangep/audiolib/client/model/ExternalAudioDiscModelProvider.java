package ie.orangep.audiolib.client.model;

import net.minecraft.util.Identifier;

public final class ExternalAudioDiscModelProvider {
    private static final Identifier DISC_MODEL = Identifier.of("audiolib", "item/external_audio_disc");

    private ExternalAudioDiscModelProvider() {
    }

    public static void register() {
        DISC_MODEL.toString();
    }
}
