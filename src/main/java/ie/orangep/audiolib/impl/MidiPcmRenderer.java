package ie.orangep.audiolib.impl;

import ie.orangep.audiolib.api.AudioDecodeException;
import ie.orangep.audiolib.api.AudioDecodeOptions;
import ie.orangep.audiolib.api.AudioFormatType;
import ie.orangep.audiolib.api.AudioSampleFormat;
import ie.orangep.audiolib.api.DecodedAudio;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiMessage;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;
import javax.sound.sampled.AudioFormat;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class MidiPcmRenderer {
    private static final int META_TEMPO = 0x51;
    private static final int DEFAULT_TEMPO_MICROS_PER_QUARTER = 500_000;

    private MidiPcmRenderer() {
    }

    static DecodedAudio render(InputStream input, AudioDecodeOptions options) throws IOException, AudioDecodeException {
        Sequence sequence;
        try {
            sequence = MidiSystem.getSequence(input);
        } catch (InvalidMidiDataException exception) {
            throw new AudioDecodeException("Invalid MIDI data", exception);
        }

        AudioFormat format = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                options.sampleRate(),
                16,
                options.channels(),
                options.channels() * 2,
                options.sampleRate(),
                false
        );

        try {
            byte[] pcm = renderSequence(sequence, format);
            return new DecodedAudio(pcm, options.sampleRate(), options.channels(), AudioSampleFormat.SIGNED_16_BIT_LITTLE_ENDIAN, AudioFormatType.MIDI);
        } catch (Exception exception) {
            throw new AudioDecodeException("Could not render MIDI to PCM", exception);
        }
    }

    private static byte[] renderSequence(Sequence sequence, AudioFormat format) throws IOException {
        List<MidiEvent> events = collectEvents(sequence);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Map<Integer, ActiveNote> activeNotes = new HashMap<>();
        long previousTick = 0L;
        long previousMicros = 0L;
        long lastEventMicros = 0L;
        int tempo = DEFAULT_TEMPO_MICROS_PER_QUARTER;

        for (MidiEvent event : events) {
            long eventMicros = ticksToMicros(sequence, previousTick, event.getTick(), previousMicros, tempo);
            renderUntil(output, format, activeNotes, eventMicros);
            previousMicros = eventMicros;
            previousTick = event.getTick();
            lastEventMicros = Math.max(lastEventMicros, eventMicros);

            MidiMessage message = event.getMessage();
            if (message instanceof MetaMessage) {
                MetaMessage meta = (MetaMessage) message;
                if (meta.getType() == META_TEMPO) {
                    tempo = parseTempo(meta);
                }
            } else if (message instanceof ShortMessage) {
                applyShortMessage((ShortMessage) message, activeNotes);
            } else {
            }
        }

        long tailMicros = Math.max(lastEventMicros, sequence.getMicrosecondLength()) + 2_000_000L;
        renderUntil(output, format, activeNotes, tailMicros);
        return output.toByteArray();
    }

    private static List<MidiEvent> collectEvents(Sequence sequence) {
        List<MidiEvent> events = new ArrayList<>();
        for (Track track : sequence.getTracks()) {
            for (int i = 0; i < track.size(); i++) {
                events.add(track.get(i));
            }
        }
        events.sort(Comparator.comparingLong(MidiEvent::getTick));
        return events;
    }

    private static long ticksToMicros(Sequence sequence, long startTick, long endTick, long startMicros, int tempo) {
        long deltaTicks = Math.max(0L, endTick - startTick);
        if (sequence.getDivisionType() == Sequence.PPQ) {
            return startMicros + Math.round(deltaTicks * (tempo / (double) sequence.getResolution()));
        }

        double ticksPerSecond = sequence.getDivisionType() * sequence.getResolution();
        return startMicros + Math.round((deltaTicks / ticksPerSecond) * 1_000_000.0D);
    }

    private static int parseTempo(MetaMessage message) {
        byte[] data = message.getData();
        if (data.length != 3) {
            return DEFAULT_TEMPO_MICROS_PER_QUARTER;
        }
        return ((data[0] & 0xFF) << 16) | ((data[1] & 0xFF) << 8) | (data[2] & 0xFF);
    }

    private static void applyShortMessage(ShortMessage message, Map<Integer, ActiveNote> activeNotes) {
        int command = message.getCommand();
        int key = (message.getChannel() << 8) | message.getData1();
        if (command == ShortMessage.NOTE_ON && message.getData2() > 0) {
            activeNotes.put(key, new ActiveNote(message.getData1(), message.getData2()));
        } else if (command == ShortMessage.NOTE_OFF || command == ShortMessage.NOTE_ON) {
            activeNotes.remove(key);
        }
    }

    private static void renderUntil(ByteArrayOutputStream output, AudioFormat format, Map<Integer, ActiveNote> activeNotes, long targetMicros) {
        int frameSize = format.getFrameSize();
        long targetFrames = Math.round(targetMicros / 1_000_000.0D * format.getSampleRate());
        long currentFrames = output.size() / frameSize;
        long frames = targetFrames - currentFrames;
        for (long i = 0; i < frames; i++) {
            double sample = 0.0D;
            if (!activeNotes.isEmpty()) {
                for (ActiveNote note : activeNotes.values()) {
                    sample += note.nextSample(format.getSampleRate());
                }
                sample /= Math.sqrt(activeNotes.size());
            }

            short pcm = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(sample * 32767.0D)));
            for (int channel = 0; channel < format.getChannels(); channel++) {
                output.write(pcm & 0xFF);
                output.write((pcm >>> 8) & 0xFF);
            }
        }
    }

    private static final class ActiveNote {
        private final double frequency;
        private final double amplitude;
        private double phase;

        private ActiveNote(int midiNote, int velocity) {
            this.frequency = 440.0D * Math.pow(2.0D, (midiNote - 69) / 12.0D);
            this.amplitude = 0.18D * (velocity / 127.0D);
        }

        private double nextSample(float sampleRate) {
            double value = Math.sin(phase) * amplitude;
            phase += 2.0D * Math.PI * frequency / sampleRate;
            if (phase > 2.0D * Math.PI) {
                phase -= 2.0D * Math.PI;
            }
            return value;
        }
    }
}
