package ie.orangep.audiolib.item;

import ie.orangep.audiolib.audio.ExternalAudioEntry;
import ie.orangep.audiolib.audio.ExternalAudioLibrary;
import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.registry.Registry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AudioLibItems {
    public static final Identifier MUSIC_DISC_UNIVERSAL_ID = new Identifier("audiolib", "music_disc_universal");
    public static final Identifier MUSIC_DISC_UNIVERSAL_SOUND_ID = new Identifier("audiolib", "music_disc.universal");
    public static final Identifier EXTERNAL_AUDIO_DISC_ID = new Identifier("audiolib", "external_audio_disc");
    public static final Identifier EXTERNAL_AUDIO_DISC_SOUND_ID = new Identifier("audiolib", "external_audio_disc.placeholder");

    private static final List<Item> EXTERNAL_AUDIO_DISCS = new ArrayList<>();

    public static final ItemGroup AUDIO_TAB = FabricItemGroupBuilder.create(new Identifier("audiolib", "audio"))
            .icon(() -> new ItemStack(Items.MUSIC_DISC_13))
            .appendItems(stacks -> {
                reloadExternalAudio();
                for (ExternalAudioEntry entry : ExternalAudioLibrary.entries()) {
                    stacks.add(DynamicExternalAudioDiscItem.createStack(entry));
                }
            })
            .build();

    public static final SoundEvent MUSIC_DISC_UNIVERSAL_SOUND = new SoundEvent(MUSIC_DISC_UNIVERSAL_SOUND_ID);
    public static final SoundEvent EXTERNAL_AUDIO_DISC_SOUND = new SoundEvent(EXTERNAL_AUDIO_DISC_SOUND_ID);
    public static final Item MUSIC_DISC_UNIVERSAL = new AudioLibMusicDiscItem(
            15,
            MUSIC_DISC_UNIVERSAL_SOUND,
            new Item.Settings().maxCount(1).group(AUDIO_TAB).rarity(Rarity.RARE)
    );
    public static final Item EXTERNAL_AUDIO_DISC = new DynamicExternalAudioDiscItem(
            15,
            EXTERNAL_AUDIO_DISC_SOUND,
            new Item.Settings().maxCount(1).group(AUDIO_TAB).rarity(Rarity.RARE)
    );

    private AudioLibItems() {
    }

    public static void register() {
        Registry.register(Registry.SOUND_EVENT, MUSIC_DISC_UNIVERSAL_SOUND_ID, MUSIC_DISC_UNIVERSAL_SOUND);
        Registry.register(Registry.SOUND_EVENT, EXTERNAL_AUDIO_DISC_SOUND_ID, EXTERNAL_AUDIO_DISC_SOUND);
        Registry.register(Registry.ITEM, MUSIC_DISC_UNIVERSAL_ID, MUSIC_DISC_UNIVERSAL);
        Registry.register(Registry.ITEM, EXTERNAL_AUDIO_DISC_ID, EXTERNAL_AUDIO_DISC);

        for (ExternalAudioEntry entry : ExternalAudioLibrary.entries()) {
            Registry.register(Registry.SOUND_EVENT, entry.soundEventId(), entry.soundEvent());
            Item disc = Registry.register(
                    Registry.ITEM,
                    entry.itemId(),
                    new ExternalAudioDiscItem(
                            15,
                            entry.soundEvent(),
                            new Item.Settings().maxCount(1).group(AUDIO_TAB).rarity(Rarity.RARE),
                            entry
                    )
            );
            EXTERNAL_AUDIO_DISCS.add(disc);
        }
    }

    public static List<Item> externalAudioDiscs() {
        return Collections.unmodifiableList(EXTERNAL_AUDIO_DISCS);
    }

    private static final class AudioLibMusicDiscItem extends MusicDiscItem {
        private AudioLibMusicDiscItem(int comparatorOutput, SoundEvent sound, Settings settings) {
            super(comparatorOutput, sound, settings);
        }
    }

    private static void reloadExternalAudio() {
        try {
            ExternalAudioLibrary.reload();
        } catch (java.io.IOException ignored) {
        }
    }
}
