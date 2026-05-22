package ie.orangep.audiolib.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public final class ItemStackNbtCompat {
    private ItemStackNbtCompat() {
    }

    public static NbtCompound get(ItemStack stack) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        return component == null ? null : component.copyNbt();
    }

    public static NbtCompound getOrCreate(ItemStack stack) {
        NbtCompound nbt = get(stack);
        return nbt == null ? new NbtCompound() : nbt;
    }

    public static void set(ItemStack stack, NbtCompound nbt) {
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }
}
