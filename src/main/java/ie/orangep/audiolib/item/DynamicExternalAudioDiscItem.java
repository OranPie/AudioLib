package ie.orangep.audiolib.item;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import ie.orangep.audiolib.audio.ExternalAudioLibrary;
import ie.orangep.audiolib.network.AudioLibJukeboxNetworking;
import ie.orangep.audiolib.util.ItemStackNbtCompat;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.stat.Stats;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;

import java.io.IOException;

public final class DynamicExternalAudioDiscItem extends MusicDiscItem {
    private static final String TRACK_ID_KEY = "AudioLibTrackId";
    private static final String FILE_NAME_KEY = "AudioLibFileName";
    private static final String DISPLAY_NAME_KEY = "AudioLibDisplayName";

    public DynamicExternalAudioDiscItem(int comparatorOutput, SoundEvent fallbackSound, Settings settings) {
        super(comparatorOutput, fallbackSound, settings, 20);
    }

    public static ItemStack createStack(ExternalAudioEntry entry) {
        ItemStack stack = new ItemStack(AudioLibItems.EXTERNAL_AUDIO_DISC);
        NbtCompound nbt = ItemStackNbtCompat.getOrCreate(stack);
        nbt.putString(TRACK_ID_KEY, entry.trackId().toString());
        nbt.putString(FILE_NAME_KEY, entry.fileName());
        nbt.putString(DISPLAY_NAME_KEY, entry.displayName());
        ItemStackNbtCompat.set(stack, nbt);
        return stack;
    }

    public static ExternalAudioEntry resolve(ItemStack stack) {
        reloadExternalAudio();
        NbtCompound nbt = ItemStackNbtCompat.get(stack);
        if (nbt == null) {
            return null;
        }

        if (nbt.contains(TRACK_ID_KEY)) {
            try {
                ExternalAudioEntry entry = ExternalAudioLibrary.byTrackId(new Identifier(nbt.getString(TRACK_ID_KEY)));
                if (entry != null) {
                    return entry;
                }
            } catch (RuntimeException ignored) {
            }
        }

        if (nbt.contains(FILE_NAME_KEY)) {
            return ExternalAudioLibrary.byFileName(nbt.getString(FILE_NAME_KEY));
        }
        return null;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        BlockState state = context.getWorld().getBlockState(context.getBlockPos());
        if (!state.isOf(Blocks.JUKEBOX) || state.get(JukeboxBlock.HAS_RECORD)) {
            return ActionResult.PASS;
        }

        ItemStack stack = context.getStack();
        ExternalAudioEntry entry = resolve(stack);
        if (entry == null) {
            return ActionResult.PASS;
        }

        if (!context.getWorld().isClient()) {
            BlockEntity blockEntity = context.getWorld().getBlockEntity(context.getBlockPos());
            if (blockEntity instanceof JukeboxBlockEntity) {
                ((JukeboxBlockEntity) blockEntity).setDisc(stack.copy());
            }
            AudioLibJukeboxNetworking.sendPlay((ServerWorld) context.getWorld(), context.getBlockPos(), entry);
            stack.decrement(1);
            if (context.getPlayer() != null) {
                context.getPlayer().incrementStat(Stats.PLAY_RECORD);
            }
        }
        return ActionResult.success(context.getWorld().isClient());
    }

    @Override
    public MutableText getDescription() {
        return Text.literal("AudioLib - External Audio");
    }

    @Override
    public Text getName(ItemStack stack) {
        NbtCompound nbt = ItemStackNbtCompat.get(stack);
        if (nbt != null && nbt.contains(DISPLAY_NAME_KEY)) {
            return Text.literal(nbt.getString(DISPLAY_NAME_KEY));
        }
        return super.getName(stack);
    }

    private static void reloadExternalAudio() {
        try {
            ExternalAudioLibrary.reload();
        } catch (IOException ignored) {
        }
    }
}
