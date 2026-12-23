
package me.eldoria.regions.command;

import cn.nukkit.Player;
import me.eldoria.regions.Main;
import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionBounds;
import me.eldoria.regions.model.RegionType;
import me.eldoria.regions.selection.RegionSelection;
import me.eldoria.regions.selection.SelectionPoint;

import java.util.UUID;

public class RegionCommandService {

    private final Main plugin;

    public RegionCommandService(Main plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("Main cannot be null");
        }
        this.plugin = plugin;
    }

    public String execute(Player player, String[] args) {
        if (player == null) {
            return "Эту команду может использовать только игрок.";
        }

        UUID playerId = player.getUniqueId();

        if (args == null || args.length == 0) {
            return help();
        }

        String subcommand = args[0].toLowerCase();

        switch (subcommand) {
            case "pos1":
                return setPosition(player, true);

            case "pos2":
                return setPosition(player, false);

            case "selection":
            case "sel":
                return selectionInfo(playerId);

            case "clear":
                plugin.getSelectionManager().clearSelection(playerId);
                return "Выделение очищено.";

            case "create":
                if (args.length < 2) {
                    return "Использование: /rg create <название>";
                }
                return createRegion(playerId, args[1]);

            case "delete":
                if (args.length < 2) {
                    return "Использование: /rg delete <название>";
                }
                return deleteRegion(playerId, args[1]);

            case "info":
                if (args.length < 2) {
                    return "Использование: /rg info <название>";
                }
                return regionInfo(args[1]);

            default:
                return help();
        }
    }

    private String setPosition(Player player, boolean first) {
        UUID playerId = player.getUniqueId();

        SelectionPoint point = new SelectionPoint(
                player.getLevel().getName(),
                player.getFloorX(),
                player.getFloorY(),
                player.getFloorZ()
        );

        if (first) {
            plugin.getSelectionManager().setPos1(playerId, point);
        } else {
            plugin.getSelectionManager().setPos2(playerId, point);
        }

        return (first ? "Первая" : "Вторая")
                + " точка установлена: "
                + point.getX() + ", "
                + point.getY() + ", "
                + point.getZ();
    }

    private String selectionInfo(UUID playerId) {
        RegionSelection selection =
                plugin.getSelectionManager().getSelection(playerId);

        if (selection == null || !selection.isComplete()) {
            return "Выдели две точки: /rg pos1 и /rg pos2.";
        }

        if (!selection.isValid()) {
            return "Выделение некорректно.";
        }

        RegionBounds bounds = selection.getBounds();

        return "Выделение готово."
                + "\nМир: " + bounds.getWorld()
                + "\nОбъём: " + bounds.getVolume();
    }

    private String createRegion(UUID playerId, String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Укажи название региона.";
        }

        if (plugin.getRegionManager().getRegionByName(name) != null) {
            return "Регион с таким названием уже существует.";
        }

        RegionSelection selection =
                plugin.getSelectionManager().getSelection(playerId);

        if (selection == null || !selection.isValid()) {
            return "Сначала выдели две корректные точки.";
        }

        RegionBounds bounds = selection.getBounds();

        int currentCount = 0;

        for (Region region :
                plugin.getRegionManager().getOwnerRegions(playerId)) {
            if (region.getType() == RegionType.MAIN) {
                currentCount++;
            }
        }

        if (!plugin.getLimitManager().canCreateMainRegion(
                "default",
                playerId,
                currentCount
        )) {
            return "Ты достиг лимита основных регионов.";
        }

        if (!plugin.getLimitManager().canCreateMainVolume(
                "default",
                bounds.getVolume()
        )) {
            return "Превышен максимальный объём региона.";
        }

        Region region = new Region(
                UUID.randomUUID(),
                name,
                playerId,
                RegionType.MAIN,
                bounds
        );

        String validation =
                plugin.getRegionManager().validateRegion(region, null);

        if (validation != null) {
            return validation;
        }

        plugin.getRegionManager().addRegion(region);

        plugin.getSelectionManager().clearSelection(playerId);

        return "Регион " + name + " успешно создан.";
    }

    private String deleteRegion(UUID playerId, String name) {
        Region region =
                plugin.getRegionManager().getRegionByName(name);

        if (region == null) {
            return "Регион не найден.";
        }

        if (!playerId.equals(region.getOwner())) {
            return "Ты не владелец этого региона.";
        }

        plugin.getRegionManager().removeRegion(region.getId());

        return "Регион " + name + " удалён.";
    }

    private String regionInfo(String name) {
        Region region =
                plugin.getRegionManager().getRegionByName(name);

        if (region == null) {
            return "Регион не найден.";
        }

        return "Регион: " + region.getName()
                + "\nВладелец: " + region.getOwner()
                + "\nТип: " + region.getType()
                + "\nМир: " + region.getBounds().getWorld()
                + "\nОбъём: " + region.getBounds().getVolume();
    }

    private String help() {
        return "§6Команды регионов:\n"
                + "§e/rg pos1 §7— первая точка\n"
                + "§e/rg pos2 §7— вторая точка\n"
                + "§e/rg selection §7— информация о выделении\n"
                + "§e/rg clear §7— очистить выделение\n"
                + "§e/rg create <название> §7— создать регион\n"
                + "§e/rg delete <название> §7— удалить регион\n"
                + "§e/rg info <название> §7— информация о регионе";
    }
}
