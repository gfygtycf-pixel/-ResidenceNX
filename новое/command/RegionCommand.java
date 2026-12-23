
package me.eldoria.regions.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;

public class RegionCommand extends Command {

    private final RegionCommandService service;

    public RegionCommand(RegionCommandService service) {
        super(
                "rg",
                "Управление регионами Eldoria",
                "/rg help"
        );

        if (service == null) {
            throw new IllegalArgumentException(
                    "RegionCommandService не может быть null"
            );
        }

        this.service = service;

        setAliases(new String[]{
                "region",
                "regions"
        });
    }

    @Override
    public boolean execute(
            CommandSender sender,
            String commandLabel,
            String[] args
    ) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(
                    "§cЭта команда доступна только игроку."
            );
            return true;
        }

        Player player = (Player) sender;

        String response = service.execute(player, args);

        if (response != null && !response.isEmpty()) {
            player.sendMessage(
                    "§6[Элдория] §f" + response
            );
        }

        return true;
    }
}
