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

public class Main extends PluginBase {

    private static Main instance;

    private RegionManager regionManager;
    private SelectionManager selectionManager;
    private LimitManager limitManager;
    private GroupManager groupManager;

    private RegionStorage regionStorage;
    private GroupLimitsStorage groupLimitsStorage;

    private AdminPanel adminPanel;

    private boolean initialized;

    @Override
    public void onEnable() {
        instance = this;

        getLogger().info(TextFormat.GREEN + "Запуск EldoriaRegions...");

        try {
            initializeDirectories();
            initializeStorage();
            initializeManagers();
            loadData();

            initialized = true;

            getLogger().info(
                    TextFormat.GREEN + "EldoriaRegions успешно включён!"
            );

            getLogger().info("Версия: 1.0.0");
            getLogger().info("Ядро: Nukkit-MOT");
            getLogger().info(
                    "Загружено регионов: " + regionManager.getRegionCount()
            );

        } catch (Exception exception) {
            initialized = false;

            getLogger().error(
                    "Ошибка запуска EldoriaRegions: "
                            + exception.getMessage()
            );

            exception.printStackTrace();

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
    }

    private void initializeStorage() {
        File dataFolder = getDataFolder();

        regionStorage = new PropertiesRegionStorage(
                new File(dataFolder, "regions.properties").toPath()
        );

        groupLimitsStorage = new PropertiesGroupLimitsStorage(
                new File(dataFolder, "group-limits.properties")
        );
    }

    private void initializeManagers() {
        regionManager = new RegionManager(regionStorage);
        selectionManager = new SelectionManager();
        groupManager = new GroupManager();

        limitManager = new LimitManager(groupLimitsStorage);

        adminPanel = new AdminPanel(
                regionManager,
                limitManager,
                groupManager
        );
    }

    private void loadData() throws IOException {
        regionStorage.load();
        regionManager.loadFromStorage();

        limitManager.load();
    }

    @Override
    public void onDisable() {
        if (initialized) {
            saveData();
        }

        initialized = false;
        instance = null;

        getLogger().info("EldoriaRegions выключен.");
    }

    private void saveData() {
        try {
            regionManager.save();
            getLogger().info("Регионы сохранены.");
        } catch (Exception exception) {
            getLogger().error(
                    "Ошибка сохранения регионов: "
                            + exception.getMessage()
            );
            exception.printStackTrace();
        }

        try {
            limitManager.save();
            getLogger().info("Лимиты сохранены.");
        } catch (Exception exception) {
            getLogger().error(
                    "Ошибка сохранения лимитов: "
                            + exception.getMessage()
            );
            exception.printStackTrace();
        }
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

    public boolean isInitialized() {
        return initialized;
    }
}