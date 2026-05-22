package ie.orangep.audiolib.client;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import ie.orangep.audiolib.audio.ExternalAudioLibrary;
import ie.orangep.audiolib.client.sound.ExternalAudioSoundRegistrar;
import ie.orangep.audiolib.mixin.client.SoundManagerSoundsAccessor;
import ie.orangep.audiolib.network.AudioLibJukeboxNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.io.IOException;

public final class AudioLibJukeboxClient {
    private AudioLibJukeboxClient() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(AudioLibJukeboxNetworking.PLAY_PACKET, (client, handler, buffer, responseSender) -> {
            BlockPos pos = buffer.readBlockPos();
            Identifier trackId = buffer.readIdentifier();
            String fileName = buffer.readString(32767);
            String displayName = buffer.readString(32767);
            client.execute(() -> play(client, pos, trackId, fileName, displayName));
        });
        ClientPlayNetworking.registerGlobalReceiver(AudioLibJukeboxNetworking.STOP_PACKET, (client, handler, buffer, responseSender) -> {
            BlockPos pos = buffer.readBlockPos();
            client.execute(() -> stop(client, pos));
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
            client.inGameHud.setRecordPlayingOverlay(new LiteralText(displayName));
            client.worldRenderer.playSong(entry.soundEvent(), pos);
        }
    }

    private static void stop(MinecraftClient client, BlockPos pos) {
        if (client.worldRenderer != null) {
            client.worldRenderer.playSong(null, pos);
        }
    }

    private static void reloadExternalAudio() {
        try {
            ExternalAudioLibrary.reload();
        } catch (IOException ignored) {
        }
    }
}
