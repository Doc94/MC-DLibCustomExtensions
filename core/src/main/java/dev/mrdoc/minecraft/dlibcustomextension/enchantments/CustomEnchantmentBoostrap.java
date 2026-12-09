package dev.mrdoc.minecraft.dlibcustomextension.enchantments;

import dev.mrdoc.minecraft.dlibcustomextension.internal.LoggerUtils;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;

public class CustomEnchantmentBoostrap implements PluginBootstrap {

    @Override
    public void bootstrap(final BootstrapContext context) {
        LoggerUtils.info("Loading Custom Enchantment Boostrap...");
        CustomEnchantmentManager.load(context);
    }

}
