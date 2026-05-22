package ie.orangep.audiolib.client.api;

import ie.orangep.audiolib.api.AudioDecodeException;
import ie.orangep.audiolib.api.AudioDecodeOptions;
import ie.orangep.audiolib.api.DecodedAudio;
import ie.orangep.audiolib.api.minecraft.MinecraftAudioDecoder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.io.IOException;

public final class ClientAudioDecoder {
    private ClientAudioDecoder() {
    }

    public static DecodedAudio decodeResource(Identifier resourceId) throws IOException, AudioDecodeException {
        return decodeResource(resourceId, AudioDecodeOptions.defaults());
    }

    public static DecodedAudio decodeResource(Identifier resourceId, AudioDecodeOptions options) throws IOException, AudioDecodeException {
        return MinecraftAudioDecoder.decodeResource(resourceManager(), resourceId, options);
    }

    public static DecodedAudio decodeSound(Identifier soundId, String extension) throws IOException, AudioDecodeException {
        return decodeSound(soundId, extension, AudioDecodeOptions.defaults());
    }

    public static DecodedAudio decodeSound(Identifier soundId, String extension, AudioDecodeOptions options) throws IOException, AudioDecodeException {
        return MinecraftAudioDecoder.decodeSound(resourceManager(), soundId, extension, options);
    }

    private static ResourceManager resourceManager() {
        return MinecraftClient.getInstance().getResourceManager();
    }
}
