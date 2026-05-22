package ie.orangep.audiolib.client;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import ie.orangep.audiolib.audio.ExternalAudioLibrary;
import ie.orangep.audiolib.client.sound.ExternalAudioSoundRegistrar;
import ie.orangep.audiolib.mixin.client.SoundManagerSoundsAccessor;
import ie.orangep.audiolib.network.AudioLibJukeboxNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

import java.io.IOException;

public final class AudioLibJukeboxClient {
    private static final Map<BlockPos, PositionedSoundInstance> PLAYING = new HashMap<>();

    private AudioLibJukeboxClient() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(AudioLibJukeboxNetworking.PLAY_PAYLOAD, (payload, context) -> {
            BlockPos pos = payload.pos();
            Identifier trackId = payload.trackId();
            String fileName = payload.fileName();
            String displayName = payload.displayName();
            context.client().execute(() -> play(context.client(), pos, trackId, fileName, displayName));
        });
        ClientPlayNetworking.registerGlobalReceiver(AudioLibJukeboxNetworking.STOP_PAYLOAD, (payload, context) -> {
            BlockPos pos = payload.pos();
            context.client().execute(() -> stop(context.client(), pos));
        });
    }

    private static void play(MinecraftClient client, BlockPos pos, Identifier trackId, String fileName, String displayName) {
        reloadExternalAudio();
        ExternalAudioEntry entry = ExternalAudioLibrary.byTrackId(trackId);
        if (entry == null) {
            entry = ExternalAudioLibrary.byFileName(fileName);
        }
        if (entry != null && client.worldRenderer != null) {
            ExternalAudioSoundRegistrar.add(((SoundManagerSoundsAccessor) client.getSoundManager()).audiolib$getSounds(), entry);
            client.inGameHud.setRecordPlayingOverlay(Text.literal(displayName));
            stop(client, pos);
            PositionedSoundInstance sound = PositionedSoundInstance.record(entry.soundEvent(), Vec3d.of(pos));
            PLAYING.put(pos.toImmutable(), sound);
            client.getSoundManager().play(sound);
        }
    }

    private static void stop(MinecraftClient client, BlockPos pos) {
        PositionedSoundInstance sound = PLAYING.remove(pos);
        if (sound != null) {
            client.getSoundManager().stop(sound);
        }
    }

    private static void reloadExternalAudio() {
        try {
            ExternalAudioLibrary.reload();
        } catch (IOException ignored) {
        }
    }
}
