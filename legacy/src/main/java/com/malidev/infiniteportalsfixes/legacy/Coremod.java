package com.malidev.infiniteportalsfixes.legacy;

import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

/**
 * Loads Transformer. Before 1.13 Forge lets a mod change another mod's classes only through a coremod; the jar's
 * manifest names this class (see build.gradle).
 */
@IFMLLoadingPlugin.Name("infiniteportalsfixes")
public final class Coremod implements IFMLLoadingPlugin {
    @Override
    public String[] getASMTransformerClass() {
        return new String[]{"com.malidev.infiniteportalsfixes.legacy.Transformer"};
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
