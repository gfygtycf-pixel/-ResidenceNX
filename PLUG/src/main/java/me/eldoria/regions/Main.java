package me.eldoria.regions;

import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.TextFormat;

import me.eldoria.regions.gui.AdminPanel;
import me.eldoria.regions.manager.GroupManager;
import me.eldoria.regions.manager.LimitManager;
import me.eldoria.regions.manager.RegionManager;
import me.eldoria.regions.manager.SelectionManager;
import me.eldoria.regions.storage.GroupLimitsStorage;
import me.eldoria.regions.storage.PropertiesGroupLimitsStorage;
import me.eldoria.regions.storage.PropertiesRegionStorage;
import me.eldoria.regions.storage.RegionStorage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class Main extends PluginBase {

    private static Main instance;

    private RegionManager regionManager;
    private SelectionManager selectionManager;
    private LimitManager limitManager;
    private GroupManager groupManager;

    private RegionStorage regionStorage;
    private GroupLimitsStorage groupLimitsStorage;

    private AdminPanel adminPanel;

    @Override
    public void onEnable() {
        instance = this;

        getLogger().info(TextFormat.GREEN + "Запуск EldoriaRegions...");

        try {
            initializeDirectories();
            initializeManagers();
            loadData();

            getLogger().info(TextFormat.GREEN + "EldoriaRegions успешно включён!");
            getLogger().info("Версия: 1.0.0");
            getLogger().info("Ядро: Nukkit-MOT");
            getLogger().info("Загружено регионов: " + regionManager.getAllRegions().size());

        } catch (Exception exception) {
            getLogger().error(
                    "Ошибка запуска EldoriaRegions: " + exception.getMessage()
            );

            getServer().getPluginManager().disablePlugin(this);
        }
    }

    private void initializeDirectories() {
        File dataFolder = getDataFolder();

        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            throw new IllegalStateException(
                    "Не удалось создать папку плагина: " + dataFolder
            );
        }

        File regionsFolder = new File(dataFolder, "regions");

        if (!regionsFolder.exists() && !regionsFolder.mkdirs()) {
            throw new IllegalStateException(
                    "Не удалось создать папку регионов: " + regionsFolder
            );
        }
    }

    private void initializeManagers() {
        File dataFolder = getDataFolder();
        Path dataPath = dataFolder.toPath();

        regionManager = new RegionManager();
        selectionManager = new SelectionManager();
        groupManager = new GroupManager();

        regionStorage = new PropertiesRegionStorage(
                dataPath.resolve("regions.properties")
        );

        groupLimitsStorage = new PropertiesGroupLimitsStorage(
                new File(dataFolder, "group-limits.properties")
        );

        limitManager = new LimitManager(groupLimitsStorage);

        adminPanel = new AdminPanel(
                regionManager,
                limitManager,
                groupManager
        );
    }

    private void loadData() throws IOException {
        regionStorage.load();

        for (var region : regionStorage.getLoadedRegions()) {
            regionManager.addRegion(region);
        }

        limitManager.load();
    }

    @Override
    public void onDisable() {
        if (regionStorage != null) {
            try {
                regionStorage.save();
            } catch (Exception exception) {
                getLogger().error(
                        "Не удалось сохранить регионы: " + exception.getMessage()
                );
            }
        }

        if (limitManager != null) {
            try {
                limitManager.save();
            } catch (Exception exception) {
                getLogger().error(
                        "Не удалось сохранить лимиты: " + exception.getMessage()
                );
            }
        }

        getLogger().info("EldoriaRegions выключен.");
        instance = null;
    }

    public static Main getInstance() {
        return instance;
    }

    public RegionManager getRegionManager() {
        return regionManager;
    }

    public SelectionManager getSelectionManager() {
        return selectionManager;
    }

    public LimitManager getLimitManager() {
        return limitManager;
    }

    public GroupManager getGroupManager() {
        return groupManager;
    }

    public RegionStorage getRegionStorage() {
        return regionStorage;
    }

    public GroupLimitsStorage getGroupLimitsStorage() {
        return groupLimitsStorage;
    }

    public AdminPanel getAdminPanel() {
        return adminPanel;
    }
}