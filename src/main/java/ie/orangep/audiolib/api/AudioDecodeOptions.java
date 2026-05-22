package ie.orangep.audiolib.api;

public final class AudioDecodeOptions {
    public static final int DEFAULT_SAMPLE_RATE = 48000;
    public static final int DEFAULT_CHANNELS = 2;

    private final int sampleRate;
    private final int channels;

    private AudioDecodeOptions(int sampleRate, int channels) {
        if (sampleRate <= 0) {
            throw new IllegalArgumentException("sampleRate must be positive");
        }
        if (channels <= 0) {
            throw new IllegalArgumentException("channels must be positive");
        }
        this.sampleRate = sampleRate;
        this.channels = channels;
    }

    public static AudioDecodeOptions defaults() {
        return new AudioDecodeOptions(DEFAULT_SAMPLE_RATE, DEFAULT_CHANNELS);
    }

    public static Builder builder() {
        return new Builder();
    }

    public int sampleRate() {
        return sampleRate;
    }

    public int channels() {
        return channels;
    }

    public static final class Builder {
        private int sampleRate = DEFAULT_SAMPLE_RATE;
        private int channels = DEFAULT_CHANNELS;

        private Builder() {
        }

        public Builder sampleRate(int sampleRate) {
            this.sampleRate = sampleRate;
            return this;
        }

        public Builder channels(int channels) {
            this.channels = channels;
            return this;
        }

        public AudioDecodeOptions build() {
            return new AudioDecodeOptions(sampleRate, channels);
        }
    }
}
