package dev.mrdoc.minecraft.test;

import dev.mrdoc.minecraft.dlibcustomextension.DLibCustomExtensionManager;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import lombok.SneakyThrows;
import org.slf4j.Logger;

public class CoreBootstrap implements PluginBootstrap {

    @SneakyThrows
    @Override
    public void bootstrap(final BootstrapContext context) {
        final Logger logger = context.getLogger();
        try {
            logger.info("Loading DLIB boostrap for test plugin");
            DLibCustomExtensionManager.buildWithBoostrap(DLibCustomExtensionManager.ContextBoostrap.Builder.create(context).withEnchantments().withItems().withPotions().build());
            DLibCustomExtensionManager.getInstance().onBoostrap();
        } catch (Exception exception) {
            logger.error("Ocurrio un error al cargar el CoreBootstrap, el servidor sera apagado por seguridad", exception);
            System.exit(1);
        }
    }

}
