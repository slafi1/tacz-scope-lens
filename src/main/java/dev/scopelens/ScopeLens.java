package dev.scopelens;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** Точка входа мода. Работает только на клиенте. */
@Mod(value = ScopeLens.MODID, dist = Dist.CLIENT)
public class ScopeLens {
    public static final String MODID = "taczscopelens";

    public ScopeLens(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
        container.registerExtension(IConfigScreenFactory.class, ConfigurationScreen::new);

        NeoForge.EVENT_BUS.addListener(EyeTracker::onClientTick);
        NeoForge.EVENT_BUS.addListener(LensOverlay::onRenderGui);
    }
}
