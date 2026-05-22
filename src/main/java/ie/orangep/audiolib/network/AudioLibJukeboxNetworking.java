package ie.orangep.audiolib.network;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.LinkedHashSet;
import java.util.Set;

public final class AudioLibJukeboxNetworking {
    public static final Identifier PLAY_PACKET = new Identifier("audiolib", "jukebox_play");
    public static final Identifier STOP_PACKET = new Identifier("audiolib", "jukebox_stop");
    public static final CustomPayload.Id<PlayPayload> PLAY_PAYLOAD = new CustomPayload.Id<>(PLAY_PACKET);
    public static final CustomPayload.Id<StopPayload> STOP_PAYLOAD = new CustomPayload.Id<>(STOP_PACKET);
    public static final PacketCodec<RegistryByteBuf, PlayPayload> PLAY_CODEC = PacketCodec.of(
            (payload, buffer) -> {
                buffer.writeBlockPos(payload.pos);
                buffer.writeIdentifier(payload.trackId);
                buffer.writeString(payload.fileName);
                buffer.writeString(payload.displayName);
            },
            buffer -> new PlayPayload(
                    buffer.readBlockPos(),
                    buffer.readIdentifier(),
                    buffer.readString(32767),
                    buffer.readString(32767)
            )
    );
    public static final PacketCodec<RegistryByteBuf, StopPayload> STOP_CODEC = PacketCodec.of(
            (payload, buffer) -> buffer.writeBlockPos(payload.pos),
            buffer -> new StopPayload(buffer.readBlockPos())
    );

    private AudioLibJukeboxNetworking() {
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playS2C().register(PLAY_PAYLOAD, PLAY_CODEC);
        PayloadTypeRegistry.playS2C().register(STOP_PAYLOAD, STOP_CODEC);
    }

    public static void sendPlay(ServerWorld world, BlockPos pos, ExternalAudioEntry entry) {
        sendToTracking(world, pos, new PlayPayload(pos, entry.trackId(), entry.fileName(), entry.displayName()));
    }

    public static void sendStop(ServerWorld world, BlockPos pos) {
        sendToTracking(world, pos, new StopPayload(pos));
    }

    private static void sendToTracking(ServerWorld world, BlockPos pos, CustomPayload payload) {
        Set<ServerPlayerEntity> players = new LinkedHashSet<>(PlayerLookup.tracking(world, pos));
        for (ServerPlayerEntity player : players) {
            if (ServerPlayNetworking.canSend(player, payload.getId())) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    public static final class PlayPayload implements CustomPayload {
        private final BlockPos pos;
        private final Identifier trackId;
        private final String fileName;
        private final String displayName;

        public PlayPayload(BlockPos pos, Identifier trackId, String fileName, String displayName) {
            this.pos = pos;
            this.trackId = trackId;
            this.fileName = fileName;
            this.displayName = displayName;
        }

        public BlockPos pos() {
            return pos;
        }

        public Identifier trackId() {
            return trackId;
        }

        public String fileName() {
            return fileName;
        }

        public String displayName() {
            return displayName;
        }

        @Override
        public Id<? extends CustomPayload> getId() {
            return PLAY_PAYLOAD;
        }
    }

    public static final class StopPayload implements CustomPayload {
        private final BlockPos pos;

        public StopPayload(BlockPos pos) {
            this.pos = pos;
        }

        public BlockPos pos() {
            return pos;
        }

        @Override
        public Id<? extends CustomPayload> getId() {
            return STOP_PAYLOAD;
        }
    }
}
