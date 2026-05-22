package ie.orangep.audiolib.audio;

import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.nio.file.Path;

public final class ExternalAudioEntry {
    private final Identifier itemId;
    private final Identifier soundEventId;
    private final Identifier soundNameId;
    private final Identifier trackId;
    private final Path file;
    private final String fileName;
    private final String displayName;
    private final SoundEvent soundEvent;

    ExternalAudioEntry(Identifier itemId, Identifier soundEventId, Identifier soundNameId, Identifier trackId, Path file, String fileName, String displayName, SoundEvent soundEvent) {
        this.itemId = itemId;
        this.soundEventId = soundEventId;
        this.soundNameId = soundNameId;
        this.trackId = trackId;
        this.file = file;
        this.fileName = fileName;
        this.displayName = displayName;
        this.soundEvent = soundEvent;
    }

    public Identifier itemId() {
        return itemId;
    }

    public Identifier soundEventId() {
        return soundEventId;
    }

    public Identifier soundNameId() {
        return soundNameId;
    }

    public Identifier trackId() {
        return trackId;
    }

    public Path file() {
        return file;
    }

    public String fileName() {
        return fileName;
    }

    public String displayName() {
        return displayName;
    }

    public SoundEvent soundEvent() {
        return soundEvent;
    }
}
