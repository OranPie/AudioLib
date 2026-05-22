package ie.orangep.audiolib.impl;

import ie.orangep.audiolib.api.AudioCodec;
import ie.orangep.audiolib.api.AudioDecodeException;
import ie.orangep.audiolib.api.AudioDecodeOptions;
import ie.orangep.audiolib.api.AudioFormatType;
import ie.orangep.audiolib.api.DecodedAudio;

import java.io.IOException;
import java.io.InputStream;

final class MidiAudioCodec implements AudioCodec {
    @Override
    public String name() {
        return "MIDI";
    }

    @Override
    public boolean canDecode(AudioFormatType formatType) {
        return formatType == AudioFormatType.MIDI;
    }

    @Override
    public DecodedAudio decode(InputStream input, AudioDecodeOptions options) throws IOException, AudioDecodeException {
        return MidiPcmRenderer.render(input, options);
    }
}
