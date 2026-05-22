package ie.orangep.audiolib.impl;

import ie.orangep.audiolib.api.AudioCodec;
import ie.orangep.audiolib.api.AudioDecodeException;
import ie.orangep.audiolib.api.AudioDecodeOptions;
import ie.orangep.audiolib.api.AudioFormatType;
import ie.orangep.audiolib.api.AudioSampleFormat;
import ie.orangep.audiolib.api.DecodedAudio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumSet;
import java.util.Set;

final class JavaSoundAudioCodec implements AudioCodec {
    private static final Set<AudioFormatType> SUPPORTED_FORMATS = EnumSet.of(
            AudioFormatType.WAV,
            AudioFormatType.FLAC,
            AudioFormatType.MP3,
            AudioFormatType.OGG,
            AudioFormatType.M4A
    );

    @Override
    public String name() {
        return "JavaSound";
    }

    @Override
    public boolean canDecode(AudioFormatType formatType) {
        return SUPPORTED_FORMATS.contains(formatType);
    }

    @Override
    public DecodedAudio decode(InputStream input, AudioDecodeOptions options) throws IOException, AudioDecodeException {
        AudioFormatType sourceFormat = AudioFormatDetector.detect(input);
        try (AudioInputStream sourceStream = AudioSystem.getAudioInputStream(input)) {
            AudioFormat targetFormat = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    options.sampleRate(),
                    16,
                    options.channels(),
                    options.channels() * 2,
                    options.sampleRate(),
                    false
            );
            try (AudioInputStream pcmStream = AudioSystem.getAudioInputStream(targetFormat, sourceStream)) {
                return new DecodedAudio(
                    readAllBytes(pcmStream),
                    options.sampleRate(),
                    options.channels(),
                        AudioSampleFormat.SIGNED_16_BIT_LITTLE_ENDIAN,
                        sourceFormat
                );
            }
        } catch (UnsupportedAudioFileException | IllegalArgumentException exception) {
            throw new AudioDecodeException("Java Sound could not decode audio", exception);
        }
    }

    private static byte[] readAllBytes(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[16 * 1024];
        int read;
        while ((read = input.read(buffer)) >= 0) {
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }
}
