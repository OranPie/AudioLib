package ie.orangep.audiolib.client.sound;

import java.io.IOException;
import java.io.InputStream;

final class AudioFormatDetectorBridge {
    static final int READ_LIMIT = 64;

    private AudioFormatDetectorBridge() {
    }

    static boolean isOgg(InputStream input) throws IOException {
        byte[] header = new byte[4];
        int read = input.read(header);
        return read == 4 && header[0] == 'O' && header[1] == 'g' && header[2] == 'g' && header[3] == 'S';
    }
}
