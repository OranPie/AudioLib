package ie.orangep.audiolib.api;

import java.util.Arrays;

public final class DecodedAudio {
    private final byte[] pcmData;
    private final int sampleRate;
    private final int channels;
    private final AudioSampleFormat sampleFormat;
    private final AudioFormatType sourceFormat;

    public DecodedAudio(byte[] pcmData, int sampleRate, int channels, AudioSampleFormat sampleFormat, AudioFormatType sourceFormat) {
        this.pcmData = Arrays.copyOf(pcmData, pcmData.length);
        this.sampleRate = sampleRate;
        this.channels = channels;
        this.sampleFormat = sampleFormat;
        this.sourceFormat = sourceFormat;
    }

    public byte[] pcmData() {
        return Arrays.copyOf(pcmData, pcmData.length);
    }

    public int sampleRate() {
        return sampleRate;
    }

    public int channels() {
        return channels;
    }

    public AudioSampleFormat sampleFormat() {
        return sampleFormat;
    }

    public AudioFormatType sourceFormat() {
        return sourceFormat;
    }

    public long frameCount() {
        int frameSize = channels * 2;
        return frameSize == 0 ? 0 : pcmData.length / frameSize;
    }

    public double durationSeconds() {
        return sampleRate == 0 ? 0.0D : frameCount() / (double) sampleRate;
    }
}
