package me.eldoria.regions.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class RegionTabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList(
            "help",
            "pos1",
            "pos2",
            "selection",
            "clear",
            "create",
            "delete",
            "info",
            "list",
            "members",
            "flags",
            "admin"
    );

    public List<String> complete(String[] args) {
        if (args == null || args.length == 0) {
            return new ArrayList<>(SUBCOMMANDS);
        }

        if (args.length == 1) {
            return filter(SUBCOMMANDS, args[0]);
        }

        String command = args[0].toLowerCase(Locale.ROOT);

        if (command.equals("flags") && args.length == 2) {
            return filter(Arrays.asList(
                    "build",
                    "break",
                    "container",
                    "interact",
                    "pvp",
                    "explosion",
                    "fire",
                    "mob_spawn",
                    "mob_damage",
                    "item_drop",
                    "liquid_flow",
                    "redstone"
            ), args[1]);
        }

        if (command.equals("members") && args.length == 2) {
            return filter(Arrays.asList(
                    "add",
                    "remove",
                    "role",
                    "list"
            ), args[1]);
        }

        if (command.equals("members") && args.length == 3 &&
                args[1].equalsIgnoreCase("role")) {
            return filter(Arrays.asList(
                    "member",
                    "moderator"
            ), args[2]);
        }

        return Collections.emptyList();
    }

    private List<String> filter(List<String> values, String input) {
        String prefix = input == null
                ? ""
                : input.toLowerCase(Locale.ROOT);

        List<String> result = new ArrayList<>();

        for (String value : values) {
            if (value.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                result.add(value);
            }
        }

        return result;
    }
}