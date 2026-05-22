package ie.orangep.audiolib.item;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import ie.orangep.audiolib.network.AudioLibJukeboxNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.stat.Stats;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public final class ExternalAudioDiscItem extends MusicDiscItem {
    private final ExternalAudioEntry entry;

    public ExternalAudioDiscItem(int comparatorOutput, SoundEvent sound, Settings settings, ExternalAudioEntry entry) {
        super(comparatorOutput, sound, settings, 20);
        this.entry = entry;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        BlockState state = context.getWorld().getBlockState(context.getBlockPos());
        if (!state.isOf(Blocks.JUKEBOX) || state.get(JukeboxBlock.HAS_RECORD)) {
            return ActionResult.PASS;
        }

        ItemStack stack = context.getStack();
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
        return Text.literal(entry.displayName());
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal(entry.displayName());
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return "item.audiolib.external_audio_disc";
    }
}
