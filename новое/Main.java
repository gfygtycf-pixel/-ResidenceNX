
package me.eldoria.regions;

import cn.nukkit.command.CommandMap;
import cn.nukkit.plugin.PluginBase;

import me.eldoria.regions.command.RegionCommand;
import me.eldoria.regions.command.RegionCommandService;
import me.eldoria.regions.manager.AdminPanel;
import me.eldoria.regions.manager.GroupManager;
import me.eldoria.regions.manager.LimitManager;
import me.eldoria.regions.manager.RegionAccessManager;
import me.eldoria.regions.manager.RegionManager;
import me.eldoria.regions.manager.SelectionManager;
import me.eldoria.regions.storage.GroupLimitsStorage;
import me.eldoria.regions.storage.PropertiesGroupLimitsStorage;
import me.eldoria.regions.storage.PropertiesRegionStorage;
import me.eldoria.regions.storage.RegionStorage;

import java.io.File;

public class Main extends PluginBase {

    private RegionStorage regionStorage;
    private GroupLimitsStorage groupLimitsStorage;

    private RegionManager regionManager;
    private SelectionManager selectionManager;
    private GroupManager groupManager;
    private LimitManager limitManager;
    private RegionAccessManager regionAccessManager;
    private AdminPanel adminPanel;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        initializeStorage();
        initializeManagers();
        loadData();
        registerCommands();

        getLogger().info("EldoriaRegions успешно запущен.");
    }

    private void initializeStorage() {
        regionStorage = new PropertiesRegionStorage(
                new File(getDataFolder(), "regions.properties").toPath()
        );

        groupLimitsStorage = new PropertiesGroupLimitsStorage(
                new File(getDataFolder(), "group-limits.properties")
        );
    }

    private void initializeManagers() {
        regionManager = new RegionManager(regionStorage);
        selectionManager = new SelectionManager();
        groupManager = new GroupManager();
        limitManager = new LimitManager(groupLimitsStorage);
        regionAccessManager = new RegionAccessManager();

        adminPanel = new AdminPanel(
                regionManager,
                limitManager,
                groupManager
        );
    }

    private void loadData() {
        regionStorage.load();
        regionManager.loadFromStorage();

        limitManager.load();
    }

    private void registerCommands() {
        RegionCommandService service =
                new RegionCommandService(this);

        RegionCommand command =
                new RegionCommand(service);

        getServer().getCommandMap().register(
                "eldoria",
                command
        );
    }

    @Override
    public void onDisable() {
        if (regionManager != null) {
            regionManager.save();
        }

        if (limitManager != null) {
            limitManager.save();
        }

        getLogger().info("EldoriaRegions остановлен.");
    }

    public RegionManager getRegionManager() {
        return regionManager;
    }

    public SelectionManager getSelectionManager() {
        return selectionManager;
    }

    public GroupManager getGroupManager() {
        return groupManager;
    }

    public LimitManager getLimitManager() {
        return limitManager;
    }

    public RegionAccessManager getRegionAccessManager() {
        return regionAccessManager;
    }

    public AdminPanel getAdminPanel() {
        return adminPanel;
    }

    public RegionStorage getRegionStorage() {
        return regionStorage;
    }

    public GroupLimitsStorage getGroupLimitsStorage() {
        return groupLimitsStorage;
    }
}
