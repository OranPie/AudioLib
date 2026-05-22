# AudioLib

AudioLib is a Fabric 1.18.2 library mod that decodes common audio containers into PCM for other mods.

```java
try (InputStream input = Files.newInputStream(path)) {
    DecodedAudio audio = AudioDecoder.decode(input);
    byte[] pcm = audio.pcmData();
}
```

The default output format is signed 16-bit little-endian PCM, stereo, 48000 Hz. Use `AudioDecodeOptions.builder()` to request a different sample rate or channel count.

Minecraft resource-pack flow:

```java
Identifier id = new Identifier("examplemod", "sounds/music/theme.flac");
DecodedAudio audio = ClientAudioDecoder.decodeResource(id);
```

Sound-id helper flow:

```java
Identifier sound = new Identifier("examplemod", "music/theme");
DecodedAudio audio = ClientAudioDecoder.decodeSound(sound, "flac");
```

`decodeSound` maps the sound id to `assets/examplemod/sounds/music/theme.flac`. For common code or server-side resource managers, use `MinecraftAudioDecoder.decodeResource(resourceManager, id, options)` directly.

Minecraft sound-system flow:

```json
{
  "my_song": {
    "sounds": [
      {
        "name": "examplemod:music/theme.flac",
        "stream": true
      }
    ]
  }
}
```

That entry loads `assets/examplemod/sounds/music/theme.flac` through Minecraft's normal `SoundManager`.

External disc flow:

1. Start the game once with AudioLib installed. AudioLib creates `.minecraft/audio`.
2. Put supported files directly inside `.minecraft/audio`.
3. Restart the game.
4. Each file becomes an `External Audio Disc` item in the AudioLib creative tab and plays in a jukebox.
5. The disc tooltip/record name is the file name without extension.

External files are scanned at startup because Minecraft item and sound registries are fixed after mod initialization.

Runtime reload note: AudioLib can rescan `.minecraft/audio` internally with `ExternalAudioLibrary.reload()`, but Minecraft 1.18.2 cannot safely create new registered disc items after startup. A true hot-add UX should use one pre-registered reusable disc item plus NBT/file selection, or a client command/screen that refreshes the audio list and plays selected files without creating new item registry entries.

Supported input formats:

- WAV
- FLAC
- MP3
- OGG/Vorbis
- MIDI
- M4A/AAC

Decoder libraries are bundled into the Fabric jar through Loom `include`. MIDI rendering uses the JDK software synthesizer through reflection; if the runtime does not expose that synthesizer, MIDI decode fails with `AudioDecodeException`.
