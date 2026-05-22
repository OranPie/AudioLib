package ie.orangep.audiolib.mixin;

import ie.orangep.audiolib.item.DynamicExternalAudioDiscItem;
import ie.orangep.audiolib.item.ExternalAudioDiscItem;
import ie.orangep.audiolib.network.AudioLibJukeboxNetworking;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JukeboxBlock.class)
public abstract class JukeboxBlockMixin {
    @Inject(method = "removeRecord", at = @At("HEAD"))
    private void audiolib$stopExternalRecord(World world, BlockPos pos, CallbackInfo ci) {
        if (world.isClient()) {
            return;
        }

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof JukeboxBlockEntity)) {
            return;
        }

        ItemStack record = ((JukeboxBlockEntity) blockEntity).getStack(0);
        if (!record.isEmpty()
                && (record.getItem() instanceof ExternalAudioDiscItem
                || record.getItem() instanceof DynamicExternalAudioDiscItem)) {
            AudioLibJukeboxNetworking.sendStop((ServerWorld) world, pos);
        }
    }
}
