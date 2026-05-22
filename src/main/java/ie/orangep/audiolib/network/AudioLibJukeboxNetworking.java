package ie.orangep.audiolib.network;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.LinkedHashSet;
import java.util.Set;

public final class AudioLibJukeboxNetworking {
    public static final Identifier PLAY_PACKET = new Identifier("audiolib", "jukebox_play");
    public static final Identifier STOP_PACKET = new Identifier("audiolib", "jukebox_stop");

    private AudioLibJukeboxNetworking() {
    }

    public static void sendPlay(ServerWorld world, BlockPos pos, ExternalAudioEntry entry) {
        PacketByteBuf buffer = PacketByteBufs.create();
        buffer.writeBlockPos(pos);
        buffer.writeIdentifier(entry.trackId());
        buffer.writeString(entry.fileName());
        buffer.writeString(entry.displayName());
        sendToTracking(world, pos, PLAY_PACKET, buffer);
    }

    public static void sendStop(ServerWorld world, BlockPos pos) {
        PacketByteBuf buffer = PacketByteBufs.create();
        buffer.writeBlockPos(pos);
        sendToTracking(world, pos, STOP_PACKET, buffer);
    }

    private static void sendToTracking(ServerWorld world, BlockPos pos, Identifier packetId, PacketByteBuf buffer) {
        Set<ServerPlayerEntity> players = new LinkedHashSet<>(PlayerLookup.tracking(world, pos));
        for (ServerPlayerEntity player : players) {
            if (ServerPlayNetworking.canSend(player, packetId)) {
                ServerPlayNetworking.send(player, packetId, new PacketByteBuf(buffer.copy()));
            }
        }
    }
}
