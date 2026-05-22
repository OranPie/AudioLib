package ie.orangep.audiolib.api.minecraft;

import ie.orangep.audiolib.api.AudioDecodeException;
import ie.orangep.audiolib.api.AudioDecodeOptions;
import ie.orangep.audiolib.api.AudioDecoder;
import ie.orangep.audiolib.api.DecodedAudio;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public final class MinecraftAudioDecoder {
    private MinecraftAudioDecoder() {
    }

    public static DecodedAudio decodeResource(ResourceManager resourceManager, Identifier resourceId) throws IOException, AudioDecodeException {
        return decodeResource(resourceManager, resourceId, AudioDecodeOptions.defaults());
    }

    public static DecodedAudio decodeResource(ResourceManager resourceManager, Identifier resourceId, AudioDecodeOptions options) throws IOException, AudioDecodeException {
        Objects.requireNonNull(resourceManager, "resourceManager");
        Objects.requireNonNull(resourceId, "resourceId");
        Objects.requireNonNull(options, "options");

        Optional<Resource> resource = resourceManager.getResource(resourceId);
        if (resource.isEmpty()) {
            throw new IOException("Missing audio resource " + resourceId);
        }

        try (InputStream input = resource.get().getInputStream()) {
            return AudioDecoder.decode(input, options);
        }
    }

    public static DecodedAudio decodeSound(ResourceManager resourceManager, Identifier soundId, String extension) throws IOException, AudioDecodeException {
        return decodeSound(resourceManager, soundId, extension, AudioDecodeOptions.defaults());
    }

    public static DecodedAudio decodeSound(ResourceManager resourceManager, Identifier soundId, String extension, AudioDecodeOptions options) throws IOException, AudioDecodeException {
        return decodeResource(resourceManager, toSoundResourceId(soundId, extension), options);
    }

    public static Identifier toSoundResourceId(Identifier soundId, String extension) {
        Objects.requireNonNull(soundId, "soundId");
        Objects.requireNonNull(extension, "extension");

        String normalizedExtension = extension.startsWith(".") ? extension.substring(1) : extension;
        if (normalizedExtension.isEmpty()) {
            throw new IllegalArgumentException("extension must not be empty");
        }
        return new Identifier(
                soundId.getNamespace(),
                "sounds/" + soundId.getPath() + "." + normalizedExtension.toLowerCase(Locale.ROOT)
        );
    }
}
