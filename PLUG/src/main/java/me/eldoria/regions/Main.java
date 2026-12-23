
package me.eldoria.regions;

import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.TextFormat;

public class Main extends PluginBase {

    private static Main instance;

    @Override
    public void onEnable() {
        instance = this;

        getLogger().info(TextFormat.GREEN + "EldoriaRegions включён!");
        getLogger().info("Версия: 1.0.0");
        getLogger().info("Ядро: Nukkit-MOT");
    }

    @Override
    public void onDisable() {
        getLogger().info("EldoriaRegions выключен.");
    }

    public static Main getInstance() {
        return instance;
    }
}
