package ie.orangep.audiolib.api;

import java.io.IOException;
import java.io.InputStream;

public interface AudioCodec {
    String name();

    boolean canDecode(AudioFormatType formatType);

    DecodedAudio decode(InputStream input, AudioDecodeOptions options) throws IOException, AudioDecodeException;
}
