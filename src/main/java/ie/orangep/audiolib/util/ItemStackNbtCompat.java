package ie.orangep.audiolib.util;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public final class ItemStackNbtCompat {
    private ItemStackNbtCompat() {
    }

    public static NbtCompound get(ItemStack stack) {
        return stack.getTag();
    }

    public static NbtCompound getOrCreate(ItemStack stack) {
        return stack.getOrCreateTag();
    }
}
