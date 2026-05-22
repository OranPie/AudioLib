package ie.orangep.audiolib.api;

public class AudioDecodeException extends Exception {
    public AudioDecodeException(String message) {
        super(message);
    }

    public AudioDecodeException(String message, Throwable cause) {
        super(message, cause);
    }
}
