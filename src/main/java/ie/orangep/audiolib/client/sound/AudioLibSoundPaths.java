package ie.orangep.audiolib.client.sound;

import net.minecraft.util.Identifier;

import java.util.Locale;

public final class AudioLibSoundPaths {
    private static final String[] SUPPORTED_EXTENSIONS = {
            ".wav",
            ".flac",
            ".mp3",
            ".ogg",
            ".midi",
            ".mid",
            ".m4a",
            ".aac"
    };

    private AudioLibSoundPaths() {
    }

    public static boolean hasSupportedExtension(Identifier id) {
        String path = id.getPath().toLowerCase(Locale.ROOT);
        for (String extension : SUPPORTED_EXTENSIONS) {
            if (path.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }

    public static Identifier toSoundResource(Identifier id) {
        return new Identifier(id.getNamespace(), "sounds/" + id.getPath());
    }
}
