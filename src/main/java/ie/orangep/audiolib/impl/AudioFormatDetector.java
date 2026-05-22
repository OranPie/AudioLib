package ie.orangep.audiolib.impl;

import ie.orangep.audiolib.api.AudioFormatType;

import java.io.IOException;
import java.io.InputStream;

final class AudioFormatDetector {
    static final int READ_LIMIT = 4096;

    private AudioFormatDetector() {
    }

    static AudioFormatType detect(InputStream input) throws IOException {
        input.mark(READ_LIMIT);
        byte[] header = new byte[64];
        int read = input.read(header);
        input.reset();

        if (read < 4) {
            return AudioFormatType.UNKNOWN;
        }
        if (matches(header, 0, "RIFF") && read >= 12 && matches(header, 8, "WAVE")) {
            return AudioFormatType.WAV;
        }
        if (matches(header, 0, "fLaC")) {
            return AudioFormatType.FLAC;
        }
        if (matches(header, 0, "OggS")) {
            return AudioFormatType.OGG;
        }
        if (matches(header, 0, "MThd")) {
            return AudioFormatType.MIDI;
        }
        if (read >= 3 && header[0] == 'I' && header[1] == 'D' && header[2] == '3') {
            return AudioFormatType.MP3;
        }
        if ((header[0] & 0xFF) == 0xFF && (header[1] & 0xE0) == 0xE0) {
            return AudioFormatType.MP3;
        }
        if (read >= 12 && matches(header, 4, "ftyp")) {
            return AudioFormatType.M4A;
        }
        return AudioFormatType.UNKNOWN;
    }

    private static boolean matches(byte[] bytes, int offset, String value) {
        if (bytes.length < offset + value.length()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (bytes[offset + i] != (byte) value.charAt(i)) {
                return false;
            }
        }
        return true;
    }
}
