package ie.orangep.audiolib.client.sound;

import net.minecraft.client.sound.AudioStream;

import javax.sound.sampled.AudioFormat;
import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;

public final class ResourceClosingAudioStream implements AudioStream {
    private final AudioStream delegate;
    private final Closeable closeable;

    public ResourceClosingAudioStream(AudioStream delegate, Closeable closeable) {
        this.delegate = delegate;
        this.closeable = closeable;
    }

    @Override
    public AudioFormat getFormat() {
        return delegate.getFormat();
    }

    @Override
    public ByteBuffer getBuffer(int size) throws IOException {
        return delegate.getBuffer(size);
    }

    @Override
    public void close() throws IOException {
        try {
            delegate.close();
        } finally {
            closeable.close();
        }
    }
}
