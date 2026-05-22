package ie.orangep.audiolib.mixin.client;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import ie.orangep.audiolib.audio.ExternalAudioLibrary;
import ie.orangep.audiolib.api.AudioDecodeOptions;
import ie.orangep.audiolib.client.sound.DecodedAudioStream;
import ie.orangep.audiolib.client.sound.ResourceClosingAudioStream;
import net.minecraft.client.sound.AudioStream;
import net.minecraft.client.sound.OggAudioStream;
import net.minecraft.client.sound.RepeatingAudioStream;
import net.minecraft.client.sound.SoundLoader;
import net.minecraft.client.sound.StaticSound;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.util.Optional;
import java.util.concurrent.CompletionException;

@Mixin(SoundLoader.class)
public abstract class SoundLoaderMixin {
    private static final AudioDecodeOptions AUDIOLIB_POSITIONAL_OPTIONS = AudioDecodeOptions.builder()
            .channels(1)
            .build();

    @Shadow
    @Final
    private ResourceManager resourceManager;

    @Inject(method = "method_19747", at = @At("HEAD"), cancellable = true)
    private void audiolib$loadStatic(Identifier id, CallbackInfoReturnable<StaticSound> cir) {
        ExternalAudioEntry externalAudio = ExternalAudioLibrary.bySoundResource(id);
        if (externalAudio != null) {
            try (InputStream input = Files.newInputStream(externalAudio.file());
                 AudioStream stream = DecodedAudioStream.createDecoded(input, AUDIOLIB_POSITIONAL_OPTIONS)) {
                ByteBuffer buffer = stream.getBuffer(Integer.MAX_VALUE);
                cir.setReturnValue(new StaticSound(buffer, stream.getFormat()));
                return;
            } catch (IOException exception) {
                throw new CompletionException(exception);
            }
        }

        Optional<Resource> optionalResource = resourceManager.getResource(id);
        if (optionalResource.isEmpty()) {
            throw new CompletionException(new IOException("Missing sound resource " + id));
        }

        try (InputStream input = optionalResource.get().getInputStream();
             AudioStream stream = DecodedAudioStream.create(input)) {
            ByteBuffer buffer = stream instanceof OggAudioStream
                    ? ((OggAudioStream) stream).getBuffer()
                    : stream.getBuffer(Integer.MAX_VALUE);
            cir.setReturnValue(new StaticSound(buffer, stream.getFormat()));
        } catch (IOException exception) {
            throw new CompletionException(exception);
        }
    }

    @Inject(method = "method_19745", at = @At("HEAD"), cancellable = true)
    private void audiolib$loadStreamed(Identifier id, boolean repeat, CallbackInfoReturnable<AudioStream> cir) {
        ExternalAudioEntry externalAudio = ExternalAudioLibrary.bySoundResource(id);
        if (externalAudio != null) {
            try {
                InputStream input = Files.newInputStream(externalAudio.file());
                AudioStream stream = repeat
                        ? new RepeatingAudioStream(streamInput -> DecodedAudioStream.createDecoded(streamInput, AUDIOLIB_POSITIONAL_OPTIONS), input)
                        : DecodedAudioStream.createDecoded(input, AUDIOLIB_POSITIONAL_OPTIONS);
                cir.setReturnValue(new ResourceClosingAudioStream(stream, input));
                return;
            } catch (IOException exception) {
                throw new CompletionException(exception);
            }
        }

        try {
            Optional<Resource> resource = resourceManager.getResource(id);
            if (resource.isEmpty()) {
                throw new IOException("Missing sound resource " + id);
            }
            InputStream input = resource.get().getInputStream();
            AudioStream stream = repeat
                    ? new RepeatingAudioStream(DecodedAudioStream::create, input)
                    : DecodedAudioStream.create(input);
            cir.setReturnValue(new ResourceClosingAudioStream(stream, input));
        } catch (IOException exception) {
            throw new CompletionException(exception);
        }
    }
}
