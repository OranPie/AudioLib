package ie.orangep.audiolib.audio;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ExternalAudioLibrary {
    public static final String NAMESPACE = "audiolib_external";

    private static final String[] SUPPORTED_EXTENSIONS = {
            "wav",
            "flac",
            "mp3",
            "ogg",
            "midi",
            "mid",
            "m4a",
            "aac"
    };

    private static final Map<Identifier, ExternalAudioEntry> BY_SOUND_NAME = new LinkedHashMap<>();
    private static final Map<Identifier, ExternalAudioEntry> BY_TRACK_ID = new LinkedHashMap<>();
    private static final List<ExternalAudioEntry> ENTRIES = new ArrayList<>();
    private static Path audioDirectory;

    private ExternalAudioLibrary() {
    }

    public static void load() {
        audioDirectory = FabricLoader.getInstance().getGameDir().resolve("audio");
        try {
            Files.createDirectories(audioDirectory);
            reload();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load external audio directory " + audioDirectory, exception);
        }
    }

    public static void reload() throws IOException {
        scanDirectory(audioDirectory);
    }

    public static List<ExternalAudioEntry> entries() {
        return Collections.unmodifiableList(ENTRIES);
    }

    public static Path audioDirectory() {
        return audioDirectory;
    }

    public static ExternalAudioEntry bySoundName(Identifier id) {
        return BY_SOUND_NAME.get(id);
    }

    public static ExternalAudioEntry byTrackId(Identifier id) {
        return BY_TRACK_ID.get(id);
    }

    public static ExternalAudioEntry byFileName(String fileName) {
        for (ExternalAudioEntry entry : ENTRIES) {
            if (entry.fileName().equals(fileName)) {
                return entry;
            }
        }
        return null;
    }

    public static ExternalAudioEntry bySoundEvent(Identifier id) {
        for (ExternalAudioEntry entry : ENTRIES) {
            if (entry.soundEventId().equals(id)) {
                return entry;
            }
        }
        return null;
    }

    public static ExternalAudioEntry bySoundResource(Identifier id) {
        if (!NAMESPACE.equals(id.getNamespace())) {
            return null;
        }

        String path = id.getPath();
        if (!path.startsWith("sounds/")) {
            return null;
        }
        return bySoundName(new Identifier(id.getNamespace(), path.substring("sounds/".length())));
    }

    private static void scanDirectory(Path directory) throws IOException {
        ENTRIES.clear();
        BY_SOUND_NAME.clear();
        BY_TRACK_ID.clear();

        List<Path> files = new ArrayList<>();
        try (java.util.stream.Stream<Path> stream = Files.list(directory)) {
            stream.filter(Files::isRegularFile)
                    .filter(ExternalAudioLibrary::isSupported)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .forEach(files::add);
        }

        int index = 0;
        for (Path file : files) {
            String fileName = file.getFileName().toString();
            String baseName = stripExtension(fileName);
            String slug = sanitize(baseName);
            if (slug.isEmpty()) {
                slug = "track";
            }

            Identifier itemId = new Identifier(NAMESPACE, "music_disc_" + index + "_" + slug);
            Identifier soundEventId = new Identifier(NAMESPACE, "audio." + index + "." + slug);
            Identifier soundNameId = new Identifier(NAMESPACE, index + "/" + slug + "." + extension(file));
            Identifier trackId = new Identifier(NAMESPACE, sanitize(fileName) + "_" + shortHash(fileName));
            SoundEvent soundEvent = new SoundEvent(soundEventId);
            ExternalAudioEntry entry = new ExternalAudioEntry(itemId, soundEventId, soundNameId, trackId, file, fileName, baseName, soundEvent);
            ENTRIES.add(entry);
            BY_SOUND_NAME.put(soundNameId, entry);
            BY_TRACK_ID.put(trackId, entry);
            index++;
        }
    }

    private static boolean isSupported(Path path) {
        String extension = extension(path);
        for (String supported : SUPPORTED_EXTENSIONS) {
            if (supported.equals(extension)) {
                return true;
            }
        }
        return false;
    }

    private static String extension(Path path) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? name : name.substring(0, dot);
    }

    private static String sanitize(String value) {
        StringBuilder builder = new StringBuilder();
        boolean lastUnderscore = false;
        for (int i = 0; i < value.length(); i++) {
            char c = Character.toLowerCase(value.charAt(i));
            boolean allowed = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
            if (allowed) {
                builder.append(c);
                lastUnderscore = false;
            } else if (!lastUnderscore) {
                builder.append('_');
                lastUnderscore = true;
            }
        }
        while (builder.length() > 0 && builder.charAt(builder.length() - 1) == '_') {
            builder.deleteCharAt(builder.length() - 1);
        }
        return builder.toString();
    }

    private static String shortHash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < 4 && i < bytes.length; i++) {
                builder.append(String.format(Locale.ROOT, "%02x", bytes[i] & 0xFF));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            return Integer.toHexString(value.hashCode());
        }
    }
}
