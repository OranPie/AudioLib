package ie.orangep.audiolib.impl;

import ie.orangep.audiolib.api.AudioCodec;
import ie.orangep.audiolib.api.AudioDecodeException;
import ie.orangep.audiolib.api.AudioDecodeOptions;
import ie.orangep.audiolib.api.AudioFormatType;
import ie.orangep.audiolib.api.DecodedAudio;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public final class AudioDecoderRegistryImpl {
    public static final AudioDecoderRegistryImpl INSTANCE = new AudioDecoderRegistryImpl();

    private final List<AudioCodec> codecs = new CopyOnWriteArrayList<>();

    private AudioDecoderRegistryImpl() {
        register(new MidiAudioCodec());
        register(new JavaSoundAudioCodec());
    }

    public void register(AudioCodec codec) {
        codecs.add(Objects.requireNonNull(codec, "codec"));
    }

    public DecodedAudio decode(InputStream input, AudioDecodeOptions options) throws IOException, AudioDecodeException {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(options, "options");

        byte[] data = readAllBytes(input);
        AudioFormatType formatType = AudioFormatDetector.detect(new ByteArrayInputStream(data));
        if (formatType == AudioFormatType.UNKNOWN) {
            throw new AudioDecodeException("Unsupported or unknown audio format");
        }

        AudioDecodeException lastFailure = null;
        for (AudioCodec codec : codecs) {
            if (!codec.canDecode(formatType)) {
                continue;
            }
            try {
                return codec.decode(new ByteArrayInputStream(data), options);
            } catch (AudioDecodeException exception) {
                lastFailure = exception;
            }
        }

        if (lastFailure != null) {
            throw lastFailure;
        }
        throw new AudioDecodeException("No decoder registered for " + formatType);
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
