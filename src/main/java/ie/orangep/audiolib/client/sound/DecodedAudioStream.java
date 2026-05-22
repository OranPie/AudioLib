package ie.orangep.audiolib.client.sound;

import ie.orangep.audiolib.api.AudioDecodeException;
import ie.orangep.audiolib.api.AudioDecodeOptions;
import ie.orangep.audiolib.api.AudioDecoder;
import ie.orangep.audiolib.api.DecodedAudio;
import net.minecraft.client.sound.AudioStream;
import net.minecraft.client.sound.OggAudioStream;
import org.lwjgl.BufferUtils;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class DecodedAudioStream implements AudioStream {
    private final AudioFormat format;
    private final byte[] pcm;
    private int offset;

    public DecodedAudioStream(InputStream input) throws IOException {
        this(input, AudioDecodeOptions.defaults());
    }

    public DecodedAudioStream(InputStream input, AudioDecodeOptions options) throws IOException {
        DecodedAudio decodedAudio;
        try {
            decodedAudio = AudioDecoder.decode(input, options);
        } catch (AudioDecodeException exception) {
            throw new IOException("AudioLib could not decode sound resource", exception);
        }
        this.format = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                decodedAudio.sampleRate(),
                16,
                decodedAudio.channels(),
                decodedAudio.channels() * 2,
                decodedAudio.sampleRate(),
                false
        );
        this.pcm = decodedAudio.pcmData();
    }

    public static AudioStream create(InputStream input) throws IOException {
        input = ensureMarkable(input);
        input.mark(AudioFormatDetectorBridge.READ_LIMIT);
        if (AudioFormatDetectorBridge.isOgg(input)) {
            input.reset();
            return new OggAudioStream(input);
        }
        input.reset();
        return new DecodedAudioStream(input);
    }

    public static AudioStream createDecoded(InputStream input, AudioDecodeOptions options) throws IOException {
        return new DecodedAudioStream(input, options);
    }

    @Override
    public AudioFormat getFormat() {
        return format;
    }

    @Override
    public ByteBuffer getBuffer(int size) {
        int remaining = pcm.length - offset;
        if (remaining <= 0) {
            return BufferUtils.createByteBuffer(0);
        }

        int length = Math.min(size, remaining);
        ByteBuffer buffer = BufferUtils.createByteBuffer(length);
        buffer.put(pcm, offset, length);
        buffer.flip();
        offset += length;
        return buffer;
    }

    public ByteBuffer getBuffer() {
        return getBuffer(pcm.length - offset);
    }

    @Override
    public void close() {
        offset = pcm.length;
    }

    private static InputStream ensureMarkable(InputStream input) {
        return input.markSupported() ? input : new java.io.BufferedInputStream(input);
    }
}
