package ie.orangep.audiolib.client.model;

import ie.orangep.audiolib.audio.ExternalAudioLibrary;
import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
import net.minecraft.client.render.model.UnbakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;

public final class ExternalAudioDiscModelProvider {
    private static final Identifier DISC_MODEL = new Identifier("audiolib", "item/external_audio_disc");

    private ExternalAudioDiscModelProvider() {
    }

    public static void register() {
        ModelLoadingRegistry.INSTANCE.registerVariantProvider(resourceManager -> (id, context) -> {
            if (id instanceof ModelIdentifier
                    && ExternalAudioLibrary.NAMESPACE.equals(id.getNamespace())
                    && id.getPath().startsWith("music_disc_")
                    && "inventory".equals(((ModelIdentifier) id).getVariant())) {
                UnbakedModel model = context.loadModel(DISC_MODEL);
                if (model != null) {
                    return model;
                }
            }
            return null;
        });
    }
}
