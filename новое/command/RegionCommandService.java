package me.eldoria.regions.command;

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
        this.plugin = plugin;
    }

    public String execute(UUID playerId, String[] args) {
        if (playerId == null) {
            return "Эту команду может использовать только игрок.";
        }

        if (args == null || args.length == 0) {
            return help();
        }

        String subcommand = args[0].toLowerCase();

        switch (subcommand) {
            case "pos1":
                return setPosition(playerId, true);

            case "pos2":
                return setPosition(playerId, false);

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

    private String setPosition(UUID playerId, boolean first) {
        return "Для pos1/pos2 нужен текущий блок игрока. "
                + "Привязка к Nukkit-MOT будет добавлена в игровом адаптере.";
    }

    private String selectionInfo(UUID playerId) {
        RegionSelection selection =
                plugin.getSelectionManager().getSelection(playerId);

        if (selection == null || !selection.isComplete()) {
            return "Выдели две точки: pos1 и pos2.";
        }

        RegionBounds bounds = selection.getBounds();

        return "Выделение готово. Объём: " + bounds.getVolume();
    }

    private String createRegion(UUID playerId, String name) {
        RegionSelection selection =
                plugin.getSelectionManager().getSelection(playerId);

        if (selection == null || !selection.isValid()) {
            return "Сначала сделай корректное выделение двумя точками.";
        }

        RegionBounds bounds = selection.getBounds();

        if (!plugin.getLimitManager().canCreateMainRegion(
                "default",
                playerId,
                plugin.getRegionManager()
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

        return "Регион " + name + " создан.";
    }

    private String deleteRegion(UUID playerId, String name) {
        Region region = plugin.getRegionManager().getRegionByName(name);

        if (region == null) {
            return "Регион не найден.";
        }

        if (!region.getOwner().equals(playerId)) {
            return "Ты не владелец этого региона.";
        }

        plugin.getRegionManager().removeRegion(region.getId());

        return "Регион " + name + " удалён.";
    }

    private String regionInfo(String name) {
        Region region = plugin.getRegionManager().getRegionByName(name);

        if (region == null) {
            return "Регион не найден.";
        }

        return "Регион: " + region.getName()
                + "\nВладелец: " + region.getOwner()
                + "\nТип: " + region.getType()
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