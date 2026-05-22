package ie.orangep.audiolib.api;

import ie.orangep.audiolib.impl.AudioDecoderRegistryImpl;

import java.io.IOException;
import java.io.InputStream;

public final class AudioDecoder {
    private AudioDecoder() {
    }

    public static DecodedAudio decode(InputStream input) throws IOException, AudioDecodeException {
        return decode(input, AudioDecodeOptions.defaults());
    }

    public static DecodedAudio decode(InputStream input, AudioDecodeOptions options) throws IOException, AudioDecodeException {
        return AudioDecoderRegistryImpl.INSTANCE.decode(input, options);
    }

    public static void register(AudioCodec codec) {
        AudioDecoderRegistryImpl.INSTANCE.register(codec);
    }
}
